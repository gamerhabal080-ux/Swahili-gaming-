# Swahili Games (User & Admin APKs)

## ⬇ Pakua APK Moja kwa Moja

- **[⬇ Pakua SwahiliGames-User.apk (User App)](https://github.com/gamerhabal080-ux/Swahili-gaming-/releases/download/latest-apk/SwahiliGames-User.apk)** — Home, Tafuta Game, Community, ZenoPay Donations.
- **[⬇ Pakua SwahiliGames-Admin.apk (SG Admin App)](https://github.com/gamerhabal080-ux/Swahili-gaming-/releases/download/latest-apk/SwahiliGames-Admin.apk)** — Supabase Admin login, kuongeza/kuhariri/kufuta games, links za jamii, na michango.

Ukurasa wa Releases: **[Fungua Releases (gamerhabal080-ux/Swahili-gaming-)](https://github.com/gamerhabal080-ux/Swahili-gaming-/releases/tag/latest-apk)**

*(APK zote mbili zina package ID tofauti, kwa hiyo unaweza kuzi-install zote mbili kwenye simu moja).*

## Kuunganisha Supabase & ZenoPay
1. Endesha `supabase/schema.sql` kwenye Supabase SQL Editor.
2. Tengeneza Admin user kwenye **Authentication → Users** na ongeza email yake kwenye `public.admin_users`.
3. Weka GitHub Secrets kwenye **Settings → Secrets and variables → Actions**:
   - `SUPABASE_URL`
   - `SUPABASE_ANON_KEY`
   - `ZENOPAY_API_KEY` *(kwa uzalishaji, tumia Edge Function `supabase/functions/zenopay-create-order/index.ts`)*
   - `ADMIN_ALLOWED_EMAILS`
