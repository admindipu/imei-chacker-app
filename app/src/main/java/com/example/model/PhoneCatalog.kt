package com.example.model

import androidx.compose.ui.graphics.Color

enum class PortalCategory(val label: String) {
    WARRANTY("Warranty & Coverage"),
    SERVICE_CENTER("Service Centers"),
    REPAIR_PARTS("Repair & Parts"),
    AUTHENTICITY("Authenticity Check"),
    UNIVERSAL_SPECS("All IMEI Details")
}

data class OfficialPortal(
    val title: String,
    val url: String,
    val category: PortalCategory,
    val description: String
)

data class PhoneBrand(
    val id: String,
    val name: String,
    val subtitle: String,
    val accentColor: Color,
    val supportsSerialPrimary: Boolean = false,
    val supportsSerialOption: Boolean = false,
    val officialDomainLabel: String,
    val portals: List<OfficialPortal>,
    val models: List<String>
)

object PhoneCatalog {

    private fun universalPortals(imeiPlaceholderUrl: String = "https://www.imei.info/"): List<OfficialPortal> =
        listOf(
            OfficialPortal(
                title = "IMEI.info Full Check",
                url = imeiPlaceholderUrl,
                category = PortalCategory.UNIVERSAL_SPECS,
                description = "Carrier, blacklist, specs & TAC details"
            ),
            OfficialPortal(
                title = "IMEI24 All Check",
                url = "https://www.imei24.com/",
                category = PortalCategory.UNIVERSAL_SPECS,
                description = "Global IMEI & warranty lookup"
            )
        )

    val brands: List<PhoneBrand> = listOf(
        PhoneBrand(
            id = "apple",
            name = "Apple (iPhone)",
            subtitle = "Serial Number & IMEI Coverage",
            accentColor = Color(0xFF94A3B8),
            supportsSerialPrimary = true,
            supportsSerialOption = true,
            officialDomainLabel = "checkcoverage.apple.com",
            portals = listOf(
                OfficialPortal(
                    title = "Apple Check Coverage",
                    url = "https://checkcoverage.apple.com/",
                    category = PortalCategory.WARRANTY,
                    description = "Official Apple Warranty, AppleCare+ & Purchase Date"
                ),
                OfficialPortal(
                    title = "Apple Support & Repair",
                    url = "https://support.apple.com/en-in/repair",
                    category = PortalCategory.REPAIR_PARTS,
                    description = "Official battery, screen & repair pricing"
                ),
                OfficialPortal(
                    title = "Locate Apple Service",
                    url = "https://locate.apple.com/in/en/service",
                    category = PortalCategory.SERVICE_CENTER,
                    description = "Nearest Authorized Apple Service Provider"
                )
            ) + universalPortals(),
            models = listOf(
                "iPhone 16 Pro Max", "iPhone 16 Pro", "iPhone 16 Plus", "iPhone 16", "iPhone 16e",
                "iPhone 15 Pro Max", "iPhone 15 Pro", "iPhone 15 Plus", "iPhone 15",
                "iPhone 14 Pro Max", "iPhone 14 Pro", "iPhone 14 Plus", "iPhone 14",
                "iPhone 13 Pro Max", "iPhone 13 Pro", "iPhone 13", "iPhone 13 mini",
                "iPhone 12 Pro Max", "iPhone 12 Pro", "iPhone 12", "iPhone 12 mini",
                "iPhone 11 Pro Max", "iPhone 11", "iPhone SE (3rd Gen)", "iPhone XR / XS"
            )
        ),
        PhoneBrand(
            id = "samsung",
            name = "Samsung",
            subtitle = "Galaxy S, Z, A, M & F Series",
            accentColor = Color(0xFF3B82F6),
            supportsSerialOption = true,
            officialDomainLabel = "samsung.com/in/support",
            portals = listOf(
                OfficialPortal(
                    title = "Samsung Warranty & Support",
                    url = "https://www.samsung.com/in/support/warranty/",
                    category = PortalCategory.WARRANTY,
                    description = "Official Samsung India warranty & policy check"
                ),
                OfficialPortal(
                    title = "Track Repair Status",
                    url = "https://www.samsung.com/in/support/repair/track-repair/",
                    category = PortalCategory.REPAIR_PARTS,
                    description = "Check live Samsung service job sheet status"
                ),
                OfficialPortal(
                    title = "Spare Parts Price",
                    url = "https://www.samsung.com/in/support/spare-part-pricing-list-for-repair/",
                    category = PortalCategory.REPAIR_PARTS,
                    description = "Official screen, battery & board pricing"
                ),
                OfficialPortal(
                    title = "Service Centers",
                    url = "https://www.samsung.com/in/support/service-center/",
                    category = PortalCategory.SERVICE_CENTER,
                    description = "Find authorized Samsung care near Plassey / Nadia"
                )
            ) + universalPortals(),
            models = listOf(
                "Galaxy S25 Ultra", "Galaxy S25+", "Galaxy S25",
                "Galaxy S24 Ultra", "Galaxy S24+", "Galaxy S24", "Galaxy S24 FE",
                "Galaxy S23 Ultra", "Galaxy S23", "Galaxy S23 FE",
                "Galaxy Z Fold6", "Galaxy Z Flip6",
                "Galaxy A56 5G", "Galaxy A55 5G", "Galaxy A36 5G", "Galaxy A35 5G", "Galaxy A25 5G",
                "Galaxy A16 5G", "Galaxy A15 5G", "Galaxy A06",
                "Galaxy M55 5G", "Galaxy M35 5G", "Galaxy M15 5G", "Galaxy M05",
                "Galaxy F55 5G", "Galaxy F15 5G", "Galaxy F05"
            )
        ),
        PhoneBrand(
            id = "xiaomi",
            name = "Xiaomi / Redmi / POCO",
            subtitle = "Mi Verify, Redmi Note & POCO",
            accentColor = Color(0xFFF97316),
            supportsSerialOption = true,
            officialDomainLabel = "mi.com/global/verify",
            portals = listOf(
                OfficialPortal(
                    title = "Mi Official IMEI Verify",
                    url = "https://www.mi.com/global/verify/#/en/tab/imei",
                    category = PortalCategory.AUTHENTICITY,
                    description = "Official Xiaomi / Redmi / POCO IMEI & authenticity check"
                ),
                OfficialPortal(
                    title = "Xiaomi India Warranty",
                    url = "https://www.mi.com/in/service/warranty/",
                    category = PortalCategory.WARRANTY,
                    description = "Official warranty terms & coverage status"
                ),
                OfficialPortal(
                    title = "Spare Parts Price",
                    url = "https://www.mi.com/in/service/spare-parts-price/",
                    category = PortalCategory.REPAIR_PARTS,
                    description = "Official Xiaomi / Redmi display & battery rates"
                ),
                OfficialPortal(
                    title = "Mi Service Centers",
                    url = "https://www.mi.com/in/service/repair/",
                    category = PortalCategory.SERVICE_CENTER,
                    description = "Locate authorized Mi service centers"
                )
            ) + universalPortals(),
            models = listOf(
                "Xiaomi 15 Ultra", "Xiaomi 15", "Xiaomi 14 Ultra", "Xiaomi 14", "Xiaomi 14 CIVI",
                "Redmi Note 14 Pro+ 5G", "Redmi Note 14 Pro 5G", "Redmi Note 14 5G",
                "Redmi Note 13 Pro+ 5G", "Redmi Note 13 Pro 5G", "Redmi Note 13 5G",
                "Redmi 14C 5G", "Redmi 13 5G", "Redmi 13C", "Redmi A4 5G", "Redmi A3",
                "POCO X7 Pro 5G", "POCO X7 5G", "POCO X6 Pro", "POCO F6 5G",
                "POCO M7 Pro 5G", "POCO M6 Pro 5G", "POCO C75", "POCO C65"
            )
        ),
        PhoneBrand(
            id = "vivo",
            name = "Vivo / iQOO",
            subtitle = "X, V, T, Y & iQOO Series",
            accentColor = Color(0xFF06B6D4),
            officialDomainLabel = "vivo.com/in/support/IMEI",
            portals = listOf(
                OfficialPortal(
                    title = "Vivo Official IMEI Check",
                    url = "https://www.vivo.com/in/support/IMEI",
                    category = PortalCategory.WARRANTY,
                    description = "Official Vivo & iQOO IMEI authentication & warranty"
                ),
                OfficialPortal(
                    title = "Vivo Spare Parts & Support",
                    url = "https://www.vivo.com/in/support",
                    category = PortalCategory.REPAIR_PARTS,
                    description = "Check Vivo service prices & repair status"
                ),
                OfficialPortal(
                    title = "iQOO Official Support",
                    url = "https://www.iqoo.com/in/support/IMEI",
                    category = PortalCategory.AUTHENTICITY,
                    description = "Official iQOO IMEI & warranty verification"
                )
            ) + universalPortals(),
            models = listOf(
                "Vivo X200 Pro", "Vivo X200", "Vivo X100 Pro",
                "Vivo V50 5G", "Vivo V40 Pro", "Vivo V40", "Vivo V40e", "Vivo V30 Pro",
                "Vivo T4x 5G", "Vivo T3 Ultra", "Vivo T3 Pro", "Vivo T3 5G", "Vivo T3x 5G",
                "Vivo Y300 5G", "Vivo Y200 5G", "Vivo Y58 5G", "Vivo Y28s 5G", "Vivo Y18",
                "iQOO 13 5G", "iQOO 12", "iQOO Neo 10R", "iQOO Neo 9 Pro",
                "iQOO Z9s Pro", "iQOO Z9 5G", "iQOO Z9x 5G"
            )
        ),
        PhoneBrand(
            id = "oppo",
            name = "OPPO",
            subtitle = "Find, Reno, F, K & A Series",
            accentColor = Color(0xFF10B981),
            officialDomainLabel = "support.oppo.com/in",
            portals = listOf(
                OfficialPortal(
                    title = "OPPO Warranty Check",
                    url = "https://support.oppo.com/in/warranty-check/",
                    category = PortalCategory.WARRANTY,
                    description = "Official OPPO IMEI warranty & activation check"
                ),
                OfficialPortal(
                    title = "Spare Parts Price",
                    url = "https://support.oppo.com/in/spare-parts-price/",
                    category = PortalCategory.REPAIR_PARTS,
                    description = "Official OPPO display & part replacement rates"
                ),
                OfficialPortal(
                    title = "OPPO Service Centers",
                    url = "https://support.oppo.com/in/service-center/",
                    category = PortalCategory.SERVICE_CENTER,
                    description = "Authorized OPPO care center locator"
                )
            ) + universalPortals(),
            models = listOf(
                "OPPO Find X8 Pro", "OPPO Find X8",
                "OPPO Reno 13 Pro 5G", "OPPO Reno 13 5G", "OPPO Reno 12 Pro 5G", "OPPO Reno 12",
                "OPPO F29 Pro 5G", "OPPO F29 5G", "OPPO F27 Pro+ 5G", "OPPO F27 5G",
                "OPPO K12x 5G", "OPPO A5 Pro 5G", "OPPO A3 Pro 5G", "OPPO A3x 5G", "OPPO A38"
            )
        ),
        PhoneBrand(
            id = "oneplus",
            name = "OnePlus",
            subtitle = "Flagship, R & Nord Series",
            accentColor = Color(0xFFEF4444),
            supportsSerialOption = true,
            officialDomainLabel = "oneplus.in/support",
            portals = listOf(
                OfficialPortal(
                    title = "OnePlus Warranty Check",
                    url = "https://www.oneplus.in/support/warranty-check",
                    category = PortalCategory.WARRANTY,
                    description = "Official OnePlus IMEI warranty & service eligibility"
                ),
                OfficialPortal(
                    title = "OnePlus Repair Pricing",
                    url = "https://www.oneplus.in/support/repair-pricing",
                    category = PortalCategory.REPAIR_PARTS,
                    description = "Official spare parts & green-line / screen service info"
                ),
                OfficialPortal(
                    title = "OnePlus Service Centers",
                    url = "https://www.oneplus.in/support/service-center",
                    category = PortalCategory.SERVICE_CENTER,
                    description = "Authorized OnePlus service center locator"
                )
            ) + universalPortals(),
            models = listOf(
                "OnePlus 13", "OnePlus 13R", "OnePlus 12", "OnePlus 12R", "OnePlus 11 5G",
                "OnePlus Open", "OnePlus Nord 4 5G", "OnePlus Nord CE 4",
                "OnePlus Nord CE 4 Lite 5G", "OnePlus Nord 3 5G", "OnePlus Nord CE 3"
            )
        ),
        PhoneBrand(
            id = "realme",
            name = "realme",
            subtitle = "GT, Number, P, Narzo & C Series",
            accentColor = Color(0xFFEAB308),
            officialDomainLabel = "realme.com/in/support",
            portals = listOf(
                OfficialPortal(
                    title = "realme Warranty Check",
                    url = "https://www.realme.com/in/support/warranty",
                    category = PortalCategory.WARRANTY,
                    description = "Official realme IMEI warranty & activation check"
                ),
                OfficialPortal(
                    title = "realme Spare Parts Price",
                    url = "https://www.realme.com/in/support/spare-parts-price",
                    category = PortalCategory.REPAIR_PARTS,
                    description = "Official spare parts & repair estimate"
                ),
                OfficialPortal(
                    title = "realme Service Centers",
                    url = "https://www.realme.com/in/support/services",
                    category = PortalCategory.SERVICE_CENTER,
                    description = "Official service center & repair tracking"
                )
            ) + universalPortals(),
            models = listOf(
                "realme GT 7 Pro", "realme GT 6", "realme GT 6T",
                "realme 14 Pro+ 5G", "realme 14 Pro 5G", "realme 14x 5G",
                "realme 13 Pro+ 5G", "realme 13 Pro 5G", "realme 13+ 5G",
                "realme P3 Pro 5G", "realme P2 Pro 5G", "realme P1 5G",
                "realme Narzo 70 Turbo 5G", "realme Narzo 70 Pro", "realme Narzo N65",
                "realme C75", "realme C65 5G", "realme C63", "realme C61"
            )
        ),
        PhoneBrand(
            id = "motorola",
            name = "Motorola",
            subtitle = "Edge, Razr & Moto G Series",
            accentColor = Color(0xFF6366F1),
            supportsSerialOption = true,
            officialDomainLabel = "support.motorola.com",
            portals = listOf(
                OfficialPortal(
                    title = "Motorola Warranty Check",
                    url = "https://en-in.support.motorola.com/app/warranty/check",
                    category = PortalCategory.WARRANTY,
                    description = "Official Motorola IMEI / Serial warranty check"
                ),
                OfficialPortal(
                    title = "Motorola Repair & Service",
                    url = "https://en-in.support.motorola.com/app/repair",
                    category = PortalCategory.REPAIR_PARTS,
                    description = "Official repair booking & service center locator"
                )
            ) + universalPortals(),
            models = listOf(
                "Motorola Edge 50 Ultra", "Motorola Edge 50 Pro", "Motorola Edge 50",
                "Motorola Edge 50 Fusion", "Motorola Edge 50 Neo",
                "Motorola Razr 50 Ultra", "Motorola Razr 50",
                "Moto G85 5G", "Moto G64 5G", "Moto G45 5G", "Moto G35 5G", "Moto G05", "Moto E14"
            )
        ),
        PhoneBrand(
            id = "google",
            name = "Google Pixel",
            subtitle = "Pixel 9, 8 & 7 Series",
            accentColor = Color(0xFF38BDF8),
            supportsSerialOption = true,
            officialDomainLabel = "store.google.com/repair",
            portals = listOf(
                OfficialPortal(
                    title = "Google Store Repair & Warranty",
                    url = "https://store.google.com/repair",
                    category = PortalCategory.WARRANTY,
                    description = "Official Pixel IMEI / Serial warranty & repair eligibility"
                ),
                OfficialPortal(
                    title = "Pixel Warranty Lookup Info",
                    url = "https://support.google.com/pixelphone/answer/9218411",
                    category = PortalCategory.SERVICE_CENTER,
                    description = "Official Pixel warranty & authorized centers in India"
                )
            ) + universalPortals(),
            models = listOf(
                "Pixel 9 Pro Fold", "Pixel 9 Pro XL", "Pixel 9 Pro", "Pixel 9", "Pixel 9a",
                "Pixel 8 Pro", "Pixel 8", "Pixel 8a",
                "Pixel 7 Pro", "Pixel 7", "Pixel 7a", "Pixel 6a"
            )
        ),
        PhoneBrand(
            id = "nothing",
            name = "Nothing & CMF",
            subtitle = "Phone (3a), (2a), (2) & CMF",
            accentColor = Color(0xFFE2E8F0),
            officialDomainLabel = "in.nothing.tech",
            portals = listOf(
                OfficialPortal(
                    title = "Nothing Official IMEI Check",
                    url = "https://in.nothing.tech/pages/imei",
                    category = PortalCategory.WARRANTY,
                    description = "Official Nothing & CMF IMEI warranty status"
                ),
                OfficialPortal(
                    title = "Nothing Service Centers",
                    url = "https://in.nothing.tech/pages/service-center",
                    category = PortalCategory.SERVICE_CENTER,
                    description = "Find authorized Nothing service centers"
                )
            ) + universalPortals(),
            models = listOf(
                "Nothing Phone (3a) Pro", "Nothing Phone (3a)",
                "Nothing Phone (2a) Plus", "Nothing Phone (2a)",
                "Nothing Phone (2)", "Nothing Phone (1)",
                "CMF Phone 1"
            )
        ),
        PhoneBrand(
            id = "infinix",
            name = "Infinix",
            subtitle = "GT, Zero, Note, Hot & Smart",
            accentColor = Color(0xFF22C55E),
            officialDomainLabel = "carlcare.com/in",
            portals = listOf(
                OfficialPortal(
                    title = "Carlcare Official Warranty",
                    url = "https://www.carlcare.com/in/warranty-check/",
                    category = PortalCategory.WARRANTY,
                    description = "Official Carlcare IMEI warranty check for Infinix"
                ),
                OfficialPortal(
                    title = "Carlcare Service Locator",
                    url = "https://www.carlcare.com/in/service-center/",
                    category = PortalCategory.SERVICE_CENTER,
                    description = "Authorized Carlcare repair center near Plassey"
                )
            ) + universalPortals(),
            models = listOf(
                "Infinix GT 20 Pro", "Infinix Zero 40 5G", "Infinix Zero Flip",
                "Infinix Note 40 Pro+ 5G", "Infinix Note 40 Pro 5G", "Infinix Note 40X 5G",
                "Infinix Hot 50 5G", "Infinix Hot 50 Pro+", "Infinix Smart 9"
            )
        ),
        PhoneBrand(
            id = "tecno",
            name = "TECNO",
            subtitle = "Phantom, Camon, Pova & Spark",
            accentColor = Color(0xFF2563EB),
            officialDomainLabel = "carlcare.com/in",
            portals = listOf(
                OfficialPortal(
                    title = "Carlcare Official Warranty",
                    url = "https://www.carlcare.com/in/warranty-check/",
                    category = PortalCategory.WARRANTY,
                    description = "Official Carlcare IMEI warranty check for TECNO"
                ),
                OfficialPortal(
                    title = "TECNO Service & Support",
                    url = "https://www.tecno-mobile.in/support/",
                    category = PortalCategory.SERVICE_CENTER,
                    description = "Official TECNO India service portal"
                )
            ) + universalPortals(),
            models = listOf(
                "TECNO Phantom V Fold2 5G", "TECNO Phantom V Flip2",
                "TECNO Camon 30 Premier", "TECNO Camon 30 5G",
                "TECNO Pova 6 Pro 5G", "TECNO Pova 6 Neo",
                "TECNO Spark 30C 5G", "TECNO Spark Go 1", "TECNO Pop 9 5G"
            )
        ),
        PhoneBrand(
            id = "itel",
            name = "itel",
            subtitle = "S, P, A & Zeno Series",
            accentColor = Color(0xFFDC2626),
            officialDomainLabel = "carlcare.com/in",
            portals = listOf(
                OfficialPortal(
                    title = "Carlcare Official Warranty",
                    url = "https://www.carlcare.com/in/warranty-check/",
                    category = PortalCategory.WARRANTY,
                    description = "Official Carlcare IMEI warranty check for itel"
                ),
                OfficialPortal(
                    title = "itel India Support",
                    url = "https://www.itel-india.com/support/",
                    category = PortalCategory.SERVICE_CENTER,
                    description = "Official itel service & warranty policy"
                )
            ) + universalPortals(),
            models = listOf(
                "itel S25 Ultra", "itel P55 5G", "itel Color Pro 5G",
                "itel A80", "itel A50", "itel Zeno 10", "itel Keypad Feature Phone"
            )
        ),
        PhoneBrand(
            id = "lava",
            name = "Lava",
            subtitle = "Agni, Blaze, Storm & Yuva",
            accentColor = Color(0xFFFB7185),
            officialDomainLabel = "lavamobiles.com",
            portals = listOf(
                OfficialPortal(
                    title = "Lava Warranty Check",
                    url = "https://www.lavamobiles.com/warranty-check",
                    category = PortalCategory.WARRANTY,
                    description = "Official Lava IMEI warranty & free home service"
                ),
                OfficialPortal(
                    title = "Lava Service Centers",
                    url = "https://www.lavamobiles.com/service-center",
                    category = PortalCategory.SERVICE_CENTER,
                    description = "Official Lava service center locator"
                )
            ) + universalPortals(),
            models = listOf(
                "Lava Agni 3 5G", "Lava Agni 2 5G", "Lava Blaze Duo 5G",
                "Lava Blaze X 5G", "Lava Blaze Curve 5G", "Lava Storm 5G",
                "Lava Yuva 5G", "Lava O3 Pro"
            )
        ),
        PhoneBrand(
            id = "nokia",
            name = "Nokia / HMD",
            subtitle = "HMD Skyline, Crest & Nokia",
            accentColor = Color(0xFF0EA5E9),
            officialDomainLabel = "hmd.com/en_in/support",
            portals = listOf(
                OfficialPortal(
                    title = "HMD / Nokia Official Support",
                    url = "https://www.hmd.com/en_in/support",
                    category = PortalCategory.WARRANTY,
                    description = "Official HMD & Nokia warranty & care support"
                )
            ) + universalPortals(),
            models = listOf(
                "HMD Skyline", "HMD Fusion", "HMD Crest Max", "HMD Crest",
                "Nokia G42 5G", "Nokia X30 5G", "Nokia C32", "Nokia 105 / 110 Feature Phone"
            )
        ),
        PhoneBrand(
            id = "honor",
            name = "HONOR",
            subtitle = "Magic, 200 & X Series",
            accentColor = Color(0xFF8B5CF6),
            supportsSerialOption = true,
            officialDomainLabel = "honor.com/in/support",
            portals = listOf(
                OfficialPortal(
                    title = "HONOR Warranty Query",
                    url = "https://www.honor.com/in/support/warranty-query/",
                    category = PortalCategory.WARRANTY,
                    description = "Official HONOR SN / IMEI warranty lookup"
                )
            ) + universalPortals(),
            models = listOf(
                "HONOR 200 Pro 5G", "HONOR 200 5G", "HONOR X9b 5G",
                "HONOR 90 5G", "HONOR Magic6 Pro"
            )
        ),
        PhoneBrand(
            id = "huawei",
            name = "HUAWEI",
            subtitle = "Pura, Mate & Nova Series",
            accentColor = Color(0xFFE11D48),
            supportsSerialOption = true,
            officialDomainLabel = "consumer.huawei.com",
            portals = listOf(
                OfficialPortal(
                    title = "Huawei Warranty Query",
                    url = "https://consumer.huawei.com/in/support/warranty-query/",
                    category = PortalCategory.WARRANTY,
                    description = "Official Huawei Serial / IMEI warranty query"
                )
            ) + universalPortals(),
            models = listOf(
                "Huawei Pura 70 Ultra", "Huawei Mate X5", "Huawei Mate 60 Pro", "Huawei Nova 12"
            )
        ),
        PhoneBrand(
            id = "asus",
            name = "ASUS ROG / Zenfone",
            subtitle = "ROG Gaming & Zenfone Series",
            accentColor = Color(0xFFF43F5E),
            supportsSerialOption = true,
            officialDomainLabel = "asus.com/in/support",
            portals = listOf(
                OfficialPortal(
                    title = "ASUS Warranty Inquiry",
                    url = "https://www.asus.com/in/support/warranty-status-inquiry/",
                    category = PortalCategory.WARRANTY,
                    description = "Official ASUS Serial / IMEI warranty status"
                )
            ) + universalPortals(),
            models = listOf(
                "ROG Phone 9 Pro", "ROG Phone 8 Pro", "ROG Phone 8", "Zenfone 11 Ultra"
            )
        ),
        PhoneBrand(
            id = "sony",
            name = "Sony Xperia",
            subtitle = "Xperia 1, 5 & 10 Series",
            accentColor = Color(0xFF64748B),
            officialDomainLabel = "sony.co.in/electronics/support",
            portals = listOf(
                OfficialPortal(
                    title = "Sony Official Support",
                    url = "https://www.sony.co.in/electronics/support",
                    category = PortalCategory.WARRANTY,
                    description = "Official Sony warranty & repair lookup"
                )
            ) + universalPortals(),
            models = listOf(
                "Xperia 1 VI", "Xperia 10 VI", "Xperia 5 V", "Xperia 1 V"
            )
        ),
        PhoneBrand(
            id = "other",
            name = "Other / Universal",
            subtitle = "Any Brand • GSMA & All Specs",
            accentColor = Color(0xFF14B8A6),
            supportsSerialOption = true,
            officialDomainLabel = "imei.info",
            portals = universalPortals() + listOf(
                OfficialPortal(
                    title = "IMEICheck.com",
                    url = "https://imeicheck.com/",
                    category = PortalCategory.AUTHENTICITY,
                    description = "Universal brand, warranty & carrier lookup"
                )
            ),
            models = listOf(
                "Custom Model (Type Below)"
            )
        )
    )
}
