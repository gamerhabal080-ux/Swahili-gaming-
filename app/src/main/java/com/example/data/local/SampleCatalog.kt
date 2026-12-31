package com.example.data.local

import androidx.annotation.DrawableRes
import com.example.R
import com.example.data.model.CommunityLink
import com.example.data.model.GameItem
import com.example.data.model.GameRequirement

object SampleCatalog {

    @DrawableRes
    fun fallbackDrawableFor(key: String): Int = when (key.lowercase()) {
        "racing" -> R.drawable.img_cover_racing
        "action" -> R.drawable.img_cover_action
        "retro" -> R.drawable.img_cover_retro
        "thriller" -> R.drawable.img_cover_thriller
        else -> R.drawable.img_cover_racing
    }

    // Preview catalog modeled directly after the reference screenshots so the app renders crisply
    // before SUPABASE_URL and SUPABASE_ANON_KEY are configured. Live Supabase data overrides this.
    val previewGames: List<GameItem> = listOf(
        GameItem(
            id = "nfs-mw-lite",
            title = "Need for speed most wanted LITE",
            platform = "PC",
            sizeLabel = "1.9GB",
            views = 381,
            downloadUrl = "https://www.mediafire.com/",
            fallbackArt = "racing",
            description = "Mbio za magari za usiku zilizooptimized kwa simu kupitia Winlator na GameHub.",
            requirements = listOf(
                GameRequirement("Winlator", "Original", "https://github.com/brunodev85/winlator/releases"),
                GameRequirement("GameNative", "Best", "https://github.com/"),
                GameRequirement("Game hub", "Best", "https://gamehub.xiaoji.com/"),
                GameRequirement("Winlator ludashi", "Performance", "https://github.com/"),
            ),
        ),
        GameItem(
            id = "nfs-mw-redux-v3",
            title = "NFS MOST WANTED REDUX V3",
            platform = "PC",
            sizeLabel = "6GB",
            views = 335,
            downloadUrl = "https://www.mediafire.com/",
            fallbackArt = "racing",
            description = "Toleo lenye graphics bora za HD, magari mapya na shaders za kisasa.",
            requirements = listOf(
                GameRequirement("Winlator", "Original", "https://github.com/brunodev85/winlator/releases"),
                GameRequirement("Game hub", "Best", "https://gamehub.xiaoji.com/"),
            ),
        ),
        GameItem(
            id = "xmen-wolverine-psp",
            title = "X-Men Origins: Wolverine",
            platform = "PSP",
            sizeLabel = "500MB",
            views = 231,
            downloadUrl = "https://drive.google.com/",
            fallbackArt = "action",
            description = "Action game ya kishujaa inayokimbia vizuri kwenye PPSSPP kwa 60fps.",
            requirements = listOf(
                GameRequirement("PPSSPP Gold", "Best", "https://www.ppsspp.org/download/"),
                GameRequirement("ZArchiver", "Extract ISO", "https://play.google.com/store/apps/details?id=ru.zdevs.zarchiver"),
            ),
        ),
        GameItem(
            id = "gta-vice-city-android",
            title = "Grand Theft Auto: Vice City",
            platform = "Android",
            sizeLabel = "1.6GB",
            views = 341,
            downloadUrl = "https://drive.google.com/",
            fallbackArt = "retro",
            description = "Open-world classic ya Vice City kwa simu za Android bila emulator.",
            requirements = listOf(
                GameRequirement("ZArchiver", "Extract OBB", "https://play.google.com/store/apps/details?id=ru.zdevs.zarchiver"),
            ),
        ),
        GameItem(
            id = "alan-wake-pc",
            title = "Alan Wake",
            platform = "PC",
            sizeLabel = "8.2GB",
            views = 194,
            downloadUrl = "https://www.mediafire.com/",
            fallbackArt = "thriller",
            description = "Psychological action thriller yenye mwanga na hadithi ya kusisimua.",
            requirements = listOf(
                GameRequirement("Winlator", "Original", "https://github.com/brunodev85/winlator/releases"),
                GameRequirement("GameNative", "Best", "https://github.com/"),
            ),
        ),
        GameItem(
            id = "god-of-war-ps2",
            title = "God of War II",
            platform = "PS2",
            sizeLabel = "4.1GB",
            views = 289,
            downloadUrl = "https://drive.google.com/",
            fallbackArt = "action",
            description = "Hadithi ya Kratos iliyorekebishwa kucheza kwa AetherSX2 / NetherSX2.",
            requirements = listOf(
                GameRequirement("NetherSX2", "Best", "https://github.com/"),
                GameRequirement("ZArchiver", "Extract ISO", "https://play.google.com/store/apps/details?id=ru.zdevs.zarchiver"),
            ),
        ),
        GameItem(
            id = "tekken-6-ps3",
            title = "Tekken Tag Tournament 2",
            platform = "PS3",
            sizeLabel = "12GB",
            views = 152,
            downloadUrl = "https://drive.google.com/",
            fallbackArt = "action",
            description = "Mapigano ya classic ya PS3 yenye wahusika wengi na mode za online.",
            requirements = listOf(
                GameRequirement("RPCS3 / RPCSX", "Emulator", "https://rpcs3.net/download"),
            ),
        ),
        GameItem(
            id = "zelda-switch",
            title = "Burnout Paradise Remastered",
            platform = "Nintendo Switch",
            sizeLabel = "3.9GB",
            views = 118,
            downloadUrl = "https://www.mediafire.com/",
            fallbackArt = "retro",
            description = "Mbio za kasi na stunts kwenye mji mkubwa wa Paradise City.",
            requirements = listOf(
                GameRequirement("Sudachi / Citron", "Best", "https://github.com/"),
                GameRequirement("Prod Keys", "Required", "https://github.com/"),
            ),
        ),
        GameItem(
            id = "halo-reach-x360",
            title = "Forza Horizon Classic",
            platform = "Xbox 360",
            sizeLabel = "7.4GB",
            views = 104,
            downloadUrl = "https://www.mediafire.com/",
            fallbackArt = "racing",
            description = "Festival ya mbio za open-world yenye magari maarufu ya Xbox 360.",
            requirements = listOf(
                GameRequirement("Xenia Canary", "Windows / Winlator", "https://xenia.jp/download/"),
            ),
        ),
        GameItem(
            id = "alien-isolation-android",
            title = "Alien: Isolation",
            platform = "Android",
            sizeLabel = "11GB",
            views = 216,
            downloadUrl = "https://drive.google.com/",
            fallbackArt = "thriller",
            description = "Survival horror ya sci-fi yenye ubora wa console moja kwa moja kwenye Android.",
            requirements = listOf(
                GameRequirement("ZArchiver", "Extract Data", "https://play.google.com/store/apps/details?id=ru.zdevs.zarchiver"),
            ),
        ),
    )

    val previewCommunityLinks: List<CommunityLink> = listOf(
        CommunityLink(
            id = "whatsapp",
            title = "WhatsApp Channel",
            description = "Pata updates za games mpya kwenye WhatsApp.",
            platformKey = "whatsapp",
            url = "https://whatsapp.com/channel/",
            sortOrder = 1,
        ),
        CommunityLink(
            id = "telegram",
            title = "Telegram",
            description = "Jiunge na group ya Telegram kwa msaada wa moja kwa moja.",
            platformKey = "telegram",
            url = "https://t.me/",
            sortOrder = 2,
        ),
        CommunityLink(
            id = "youtube",
            title = "YouTube",
            description = "Tutorial za jinsi ya ku-install na kucheza games.",
            platformKey = "youtube",
            url = "https://www.youtube.com/",
            sortOrder = 3,
        ),
        CommunityLink(
            id = "tiktok",
            title = "TikTok",
            description = "Clips fupi za gameplay na review.",
            platformKey = "tiktok",
            url = "https://www.tiktok.com/",
            sortOrder = 4,
        ),
        CommunityLink(
            id = "instagram",
            title = "Instagram",
            description = "Follow kwa pictures na reels za gaming.",
            platformKey = "instagram",
            url = "https://www.instagram.com/",
            sortOrder = 5,
        ),
    )
}
