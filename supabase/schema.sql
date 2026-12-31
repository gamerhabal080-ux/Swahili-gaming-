-- Swahili Games Supabase Schema + Row Level Security (RLS)
-- Paste and run this file in your Supabase SQL Editor.

create extension if not exists "pgcrypto";

-- 1. Admin allowlist table (add your Supabase Auth user email here)
create table if not exists public.admin_users (
  email text primary key,
  created_at timestamptz not null default now()
);

-- Example: replace with your real admin email after creating the user in Supabase Auth
-- insert into public.admin_users (email) values ('gamerhabal080@gmail.com') on conflict do nothing;

-- Helper function checking whether the current JWT belongs to an authorized admin
create or replace function public.is_admin()
returns boolean
language sql
stable
security definer
set search_path = public
as $$
  select exists (
    select 1
    from public.admin_users a
    where lower(a.email) = lower(coalesce(auth.jwt() ->> 'email', ''))
  );
$$;

-- 2. Games Catalog
create table if not exists public.games (
  id text primary key default gen_random_uuid()::text,
  title text not null,
  platform text not null,
  size_label text not null,
  views integer not null default 0,
  cover_url text,
  download_url text not null,
  requirements jsonb not null default '[]'::jsonb,
  description text not null default '',
  fallback_art text not null default 'racing',
  created_at timestamptz not null default now()
);

-- 3. Community Links
create table if not exists public.community_links (
  id text primary key,
  title text not null,
  description text not null,
  platform_key text not null,
  url text not null,
  sort_order integer not null default 0
);

-- 4. ZenoPay Donations
create table if not exists public.donations (
  id uuid primary key default gen_random_uuid(),
  order_id text unique not null,
  donor_name text not null,
  donor_email text not null,
  donor_phone text not null,
  amount_tzs integer not null check (amount_tzs >= 500),
  status text not null default 'PENDING',
  created_at timestamptz not null default now()
);

-- Atomic view increment RPC for public users
create or replace function public.increment_game_views(game_id_param text)
returns void
language sql
security definer
set search_path = public
as $$
  update public.games
  set views = views + 1
  where id = game_id_param;
$$;

grant execute on function public.increment_game_views(text) to anon, authenticated;

-- Enable RLS on all tables
alter table public.admin_users enable row level security;
alter table public.games enable row level security;
alter table public.community_links enable row level security;
alter table public.donations enable row level security;

-- admin_users policies
drop policy if exists "Admins can read admin_users" on public.admin_users;
create policy "Admins can read admin_users"
  on public.admin_users for select
  to authenticated
  using (public.is_admin());

-- games policies (public read, admin write)
drop policy if exists "Public can read games" on public.games;
create policy "Public can read games"
  on public.games for select
  to anon, authenticated
  using (true);

drop policy if exists "Admins can insert games" on public.games;
create policy "Admins can insert games"
  on public.games for insert
  to authenticated
  with check (public.is_admin());

drop policy if exists "Admins can update games" on public.games;
create policy "Admins can update games"
  on public.games for update
  to authenticated
  using (public.is_admin())
  with check (public.is_admin());

drop policy if exists "Admins can delete games" on public.games;
create policy "Admins can delete games"
  on public.games for delete
  to authenticated
  using (public.is_admin());

-- community_links policies (public read, admin write)
drop policy if exists "Public can read community_links" on public.community_links;
create policy "Public can read community_links"
  on public.community_links for select
  to anon, authenticated
  using (true);

drop policy if exists "Admins can manage community_links" on public.community_links;
create policy "Admins can manage community_links"
  on public.community_links for all
  to authenticated
  using (public.is_admin())
  with check (public.is_admin());

-- donations policies (public can insert PENDING records only; admins can read all)
drop policy if exists "Anyone can insert pending donation" on public.donations;
create policy "Anyone can insert pending donation"
  on public.donations for insert
  to anon, authenticated
  with check (status = 'PENDING');

drop policy if exists "Admins can read donations" on public.donations;
create policy "Admins can read donations"
  on public.donations for select
  to authenticated
  using (public.is_admin());

drop policy if exists "Admins can update donations" on public.donations;
create policy "Admins can update donations"
  on public.donations for update
  to authenticated
  using (public.is_admin())
  with check (public.is_admin());

-- Seed default community links
insert into public.community_links (id, title, description, platform_key, url, sort_order) values
  ('whatsapp', 'WhatsApp Channel', 'Pata updates za games mpya kwenye WhatsApp.', 'whatsapp', 'https://whatsapp.com/channel/', 1),
  ('telegram', 'Telegram', 'Jiunge na group ya Telegram kwa msaada wa moja kwa moja.', 'telegram', 'https://t.me/', 2),
  ('youtube', 'YouTube', 'Tutorial za jinsi ya ku-install na kucheza games.', 'youtube', 'https://www.youtube.com/', 3),
  ('tiktok', 'TikTok', 'Clips fupi za gameplay na review.', 'tiktok', 'https://www.tiktok.com/', 4),
  ('instagram', 'Instagram', 'Follow kwa pictures na reels za gaming.', 'instagram', 'https://www.instagram.com/', 5)
on conflict (id) do nothing;
