# Swahili Games — Mwongozo wa App 2 (User & Admin) kwenye GitHub

Mradi huu umejengwa kwa mpangilio wa kukuwezesha kutumia **Supabase project moja** kwa apps mbili tofauti kwenye GitHub:

1. **Swahili Games (User App)**
   - Skrini: `HomeScreen`, `SearchScreen`, `CommunityScreen`, `GameDetailSheet`, `DonationSheet` (ZenoPay).
   - Hakuna `AdminScreen` kwenye APK ya watumiaji wa umma ukishaitenganisha kwenye repo ya User.
   - Inasoma `games` na `community_links` pekee (`SELECT` ya umma kupitia RLS).

2. **Swahili Games Admin (Admin App)**
   - Skrini: `AdminScreen` pekee kama `startDestination`.
   - Ina-login kupitia **Supabase Auth** (`email + password`) na email ya admin lazima iwepo kwenye jedwali la `public.admin_users`.
   - Inasimamia `games` (ongeza, hariri, futa), `community_links` (sasisha links), na kuangalia `donations` (ZenoPay).

## Hatua za Kuunganisha Supabase
1. Fungua Supabase SQL Editor na endesha faili `supabase/schema.sql`.
2. Kwenye Supabase Auth, tengeneza akaunti ya Admin (email + password).
3. Ongeza email hiyo kwenye jedwali la `public.admin_users`:
   ```sql
   insert into public.admin_users (email) values ('email_yako@gmail.com');
   ```
4. Kwenye AI Studio **Secrets**, weka:
   - `SUPABASE_URL`
   - `SUPABASE_ANON_KEY`
   - `ZENOPAY_API_KEY` (kwa majaribio ya haraka; kwa uzalishaji tumia Edge Function iliyopo `supabase/functions/zenopay-create-order/index.ts`)
   - `ADMIN_ALLOWED_EMAILS` (hiari, mfano `email_yako@gmail.com`)

## Kutenganisha Repos 2 kwenye GitHub
- **Repo 1 (`swahili-games-user`)**: Weka `MainActivity.kt` ikiondoa route ya `ROUTE_ADMIN` na icon ya Admin kwenye `SwahiliGamesTopBar` pamoja na `AdminScreen.kt`.
- **Repo 2 (`swahili-games-admin`)**: Weka `applicationId` tofauti (mfano `com.aistudio.swahiligames.admin`), badilisha `app_name` kuwa `Swahili Games Admin`, na weka `AdminScreen` kama skrini kuu pekee.
