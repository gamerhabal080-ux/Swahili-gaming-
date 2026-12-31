# Swahili Games (User & Admin APKs)

App ya kupata link za games (Android, PC, PSP, PS2, PS3, Nintendo Switch, Xbox 360) iliyounganishwa na **Supabase** na michango ya **ZenoPay**.

## Pakua APK (User & Admin)
Kila unapo-push code, GitHub Actions inatengeneza APK mbili tofauti ambazo unaweza kuzi-install zote mbili kwenye simu moja:

1. **SwahiliGames-User.apk** (`Swahili Games`) — App ya watumiaji (Home, Tafuta Game, Community, ZenoPay Donations).
2. **SwahiliGames-Admin.apk** (`SG Admin`) — App ya Admin (Supabase Auth login, kuongeza/kuhariri/kufuta games, kubadilisha community links, na kuona michango).

**Mahali pa kupakua:** Fungua tab ya **Releases → `Swahili Games — Latest APKs (User & Admin)`** kwenye repo hii, kisha bonyeza jina la APK unayotaka kupakua (`SwahiliGames-User.apk` au `SwahiliGames-Admin.apk`).

*(Pia viungo vya kupakua moja kwa moja vinaonekana kwenye **Actions → Build Swahili Games APKs → Summary**).*

## Kuunganisha Supabase & ZenoPay
1. Endesha `supabase/schema.sql` kwenye Supabase SQL Editor.
2. Weka GitHub Secrets kwenye **Settings → Secrets and variables → Actions**:
   - `SUPABASE_URL`
   - `SUPABASE_ANON_KEY`
   - `ZENOPAY_API_KEY` *(kwa uzalishaji, tumia Edge Function iliyopo `supabase/functions/zenopay-create-order/index.ts`)*
   - `ADMIN_ALLOWED_EMAILS`
