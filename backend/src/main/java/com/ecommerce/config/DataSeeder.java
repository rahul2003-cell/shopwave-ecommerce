package com.ecommerce.config;

import com.ecommerce.entity.*;
import com.ecommerce.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final CartRepository cartRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) {
            log.info("Data already seeded, skipping...");
            return;
        }
        log.info("🌱 Seeding ShopWave database with 250+ products...");
        seedUsers();
        Category electronics = seedCategory("Electronics", "electronics",
                "Latest gadgets, smartphones, laptops & more",
                "https://images.unsplash.com/photo-1498049794561-7780e7231661?w=600");
        Category fashion = seedCategory("Fashion", "fashion",
                "Trending clothing, footwear & accessories",
                "https://images.unsplash.com/photo-1445205170230-053b83016050?w=600");
        Category home = seedCategory("Home & Living", "home-living",
                "Furniture, décor, kitchen & appliances",
                "https://images.unsplash.com/photo-1555041469-a586c61ea9bc?w=600");
        Category sports = seedCategory("Sports & Fitness", "sports-fitness",
                "Sports gear, fitness equipment & outdoor",
                "https://images.unsplash.com/photo-1571902943202-507ec2618e8f?w=600");
        Category books = seedCategory("Books & Stationery", "books-stationery",
                "Books, e-books, stationery & office supplies",
                "https://images.unsplash.com/photo-1481627834876-b7833e8f5570?w=600");

        seedElectronics(electronics);
        seedFashion(fashion);
        seedHomeLiving(home);
        seedSports(sports);
        seedBooks(books);

        log.info("✅ Seeding complete! {} products added.", productRepository.count());
    }

    // ─────────────────────────────────────────────
    //  HELPERS
    // ─────────────────────────────────────────────
    private void seedUsers() {
        User admin = User.builder()
                .name("Admin User").email("admin@shopwave.com")
                .password(passwordEncoder.encode("admin123"))
                .phone("9999999999").role(User.Role.ADMIN).build();
        userRepository.save(admin);

        User[] customers = {
            User.builder().name("Rahul Sharma").email("rahul@example.com")
                .password(passwordEncoder.encode("password123")).phone("9876543210").role(User.Role.CUSTOMER).build(),
            User.builder().name("Priya Singh").email("priya@example.com")
                .password(passwordEncoder.encode("password123")).phone("9876543211").role(User.Role.CUSTOMER).build(),
            User.builder().name("Amit Kumar").email("amit@example.com")
                .password(passwordEncoder.encode("password123")).phone("9876543212").role(User.Role.CUSTOMER).build(),
        };
        for (User u : customers) {
            User saved = userRepository.save(u);
            cartRepository.save(Cart.builder().user(saved).build());
        }
        log.info("Users seeded. Login: admin@shopwave.com / admin123  |  rahul@example.com / password123");
    }

    private Category seedCategory(String name, String slug, String desc, String imageUrl) {
        return categoryRepository.save(Category.builder()
                .name(name).slug(slug).description(desc).imageUrl(imageUrl).build());
    }

    private Product p(String name, String desc, double price, double origPrice, int stock,
                      String brand, String sku, Category cat, boolean featured,
                      double rating, int reviews, String tags, String... images) {
        return Product.builder()
                .name(name).description(desc)
                .price(BigDecimal.valueOf(price))
                .originalPrice(origPrice > 0 ? BigDecimal.valueOf(origPrice) : null)
                .stock(stock).brand(brand).sku(sku).category(cat)
                .featured(featured).active(true)
                .averageRating(rating).totalReviews(reviews).tags(tags)
                .images(Arrays.asList(images))
                .build();
    }

    // ─────────────────────────────────────────────
    //  ELECTRONICS  (55 products)
    // ─────────────────────────────────────────────
    private void seedElectronics(Category c) {
        List<Product> products = List.of(
            // ── Smartphones ──
            p("Apple iPhone 15 Pro Max 256GB",
              "6.7\" Super Retina XDR, A17 Pro chip, 48MP triple camera, Titanium design, USB-C, Action Button. The most advanced iPhone ever built.",
              134900, 149900, 45, "Apple", "APL-IP15PROMAX-256", c, true, 4.9, 3241, "apple,iphone,smartphone,5g",
              "https://images.unsplash.com/photo-1695048133142-1a20484d2569?w=600",
              "https://images.unsplash.com/photo-1678685888221-cda773a3dcdb?w=600"),

            p("Apple iPhone 15 128GB",
              "6.1\" Super Retina XDR, A16 Bionic, 48MP main camera, Dynamic Island, USB-C. The everyday powerhouse.",
              79900, 89900, 60, "Apple", "APL-IP15-128", c, true, 4.8, 2187, "apple,iphone,smartphone",
              "https://images.unsplash.com/photo-1510557880182-3d4d3cba35a5?w=600"),

            p("Samsung Galaxy S24 Ultra 512GB",
              "6.8\" QHD+ Dynamic AMOLED, Snapdragon 8 Gen 3, 200MP camera, built-in S Pen, 5000mAh, Galaxy AI features.",
              124999, 139999, 38, "Samsung", "SAM-S24U-512", c, true, 4.8, 1892, "samsung,galaxy,android,spen",
              "https://images.unsplash.com/photo-1610945265064-0e34e5519bbf?w=600"),

            p("Samsung Galaxy S24 256GB",
              "6.2\" FHD+ Dynamic AMOLED 2X, Snapdragon 8 Gen 3, 50MP triple camera, 25W fast charging, Galaxy AI.",
              74999, 84999, 55, "Samsung", "SAM-S24-256", c, false, 4.7, 987, "samsung,galaxy,android",
              "https://images.unsplash.com/photo-1610945265064-0e34e5519bbf?w=600"),

            p("OnePlus 12 256GB",
              "6.82\" LTPO AMOLED 120Hz, Snapdragon 8 Gen 3, Hasselblad 50MP triple camera, 100W SUPERVOOC, 50W wireless.",
              64999, 74999, 70, "OnePlus", "OP-12-256", c, false, 4.6, 1123, "oneplus,android,flagship",
              "https://images.unsplash.com/photo-1598327105666-5b89351aff97?w=600"),

            p("Google Pixel 8 Pro",
              "6.7\" LTPO OLED, Google Tensor G3 chip, 50MP triple camera, 7 years of Android updates, best-in-class AI features.",
              106999, 119999, 30, "Google", "GOO-PIX8P", c, true, 4.7, 765, "google,pixel,android,ai",
              "https://images.unsplash.com/photo-1598327105666-5b89351aff97?w=600"),

            p("Xiaomi 14 Ultra",
              "6.73\" AMOLED 120Hz, Snapdragon 8 Gen 3, Leica 50MP Summilux quad camera, 90W wired + 80W wireless charging.",
              99999, 109999, 25, "Xiaomi", "MI-14U", c, false, 4.6, 543, "xiaomi,android,camera",
              "https://images.unsplash.com/photo-1601784551446-20c9e07cdbdb?w=600"),

            p("Realme GT 5 Pro 256GB",
              "6.78\" AMOLED 144Hz, Snapdragon 8 Gen 3, 50MP Sony IMX890 triple camera, 100W fast charge.",
              49999, 59999, 80, "Realme", "RME-GT5P-256", c, false, 4.4, 432, "realme,android,gaming",
              "https://images.unsplash.com/photo-1592750475338-74b7b21085ab?w=600"),

            p("iQOO 12 256GB",
              "6.78\" AMOLED 144Hz, Snapdragon 8 Gen 3, 50MP triple camera, 120W FlashCharge, Gaming optimized.",
              52999, 62999, 65, "iQOO", "IQ-12-256", c, false, 4.5, 321, "iqoo,gaming,android",
              "https://images.unsplash.com/photo-1592750475338-74b7b21085ab?w=600"),

            p("Nothing Phone (2a)",
              "6.7\" AMOLED 120Hz, Dimensity 7200 Pro, Glyph Interface 2.0, 50MP dual camera, 45W fast charging.",
              23999, 29999, 100, "Nothing", "NTH-2A", c, false, 4.3, 876, "nothing,android,design",
              "https://images.unsplash.com/photo-1601784551446-20c9e07cdbdb?w=600"),

            // ── Laptops ──
            p("Apple MacBook Pro 16\" M3 Pro",
              "16.2\" Liquid Retina XDR, M3 Pro chip (11-core CPU, 14-core GPU), 18GB RAM, 512GB SSD, 22-hour battery.",
              249900, 269900, 15, "Apple", "APL-MBP16-M3P", c, true, 4.9, 456, "apple,macbook,laptop,m3",
              "https://images.unsplash.com/photo-1517336714731-489689fd1ca8?w=600"),

            p("Apple MacBook Air 15\" M3",
              "15.3\" Liquid Retina display, M3 chip (8-core CPU, 10-core GPU), 16GB RAM, 512GB SSD, fanless design.",
              149900, 164900, 25, "Apple", "APL-MBA15-M3", c, true, 4.8, 234, "apple,macbook,laptop",
              "https://images.unsplash.com/photo-1517336714731-489689fd1ca8?w=600"),

            p("Dell XPS 15 (9530)",
              "15.6\" OLED 3.5K touch, Intel Core i9-13900H, 32GB RAM, 1TB SSD, RTX 4060 8GB, premium CNC aluminium.",
              189990, 209990, 12, "Dell", "DEL-XPS15-9530", c, true, 4.7, 189, "dell,laptop,windows,gaming",
              "https://images.unsplash.com/photo-1593642632559-0c6d3fc62b89?w=600"),

            p("HP Spectre x360 14",
              "14\" OLED 2.8K touch 360°, Intel Core Ultra 7, 32GB LPDDR5, 2TB SSD, Intel Arc graphics, pen included.",
              169990, 184990, 18, "HP", "HP-SPC-X360-14", c, false, 4.6, 145, "hp,laptop,2in1,oled",
              "https://images.unsplash.com/photo-1593642632559-0c6d3fc62b89?w=600"),

            p("Lenovo ThinkPad X1 Carbon Gen 12",
              "14\" IPS 2.8K 120Hz, Intel Core Ultra 7, 32GB RAM, 1TB SSD, MIL-SPEC durability, legendary keyboard.",
              179990, 199990, 10, "Lenovo", "LNV-X1C-G12", c, false, 4.8, 234, "lenovo,thinkpad,business,laptop",
              "https://images.unsplash.com/photo-1588872657578-7efd1f1555ed?w=600"),

            p("ASUS ROG Zephyrus G14 (2024)",
              "14\" QHD+ OLED 165Hz, AMD Ryzen 9 8945HS, RX 7600S 8GB, 32GB RAM, 1TB SSD, AniMe Matrix display.",
              154990, 169990, 20, "ASUS", "ASUS-ROG-G14-2024", c, true, 4.7, 312, "asus,rog,gaming,laptop",
              "https://images.unsplash.com/photo-1593642632559-0c6d3fc62b89?w=600"),

            p("Acer Swift 14 AI",
              "14\" 2.8K OLED 120Hz, Intel Core Ultra 7, 32GB RAM, 1TB SSD, Intel Arc, AI-powered NPU, 1.2kg ultralight.",
              99990, 114990, 35, "Acer", "ACR-SWF14-AI", c, false, 4.4, 167, "acer,laptop,ultrabook",
              "https://images.unsplash.com/photo-1588872657578-7efd1f1555ed?w=600"),

            p("Microsoft Surface Pro 10",
              "13\" PixelSense Flow 120Hz, Intel Core Ultra 5, 16GB RAM, 512GB SSD, integrated kickstand, Surface Pen support.",
              119990, 134990, 22, "Microsoft", "MS-SURF-PRO10", c, false, 4.5, 198, "microsoft,surface,2in1,windows",
              "https://images.unsplash.com/photo-1588872657578-7efd1f1555ed?w=600"),

            // ── Audio ──
            p("Sony WH-1000XM5 Headphones",
              "Industry-leading noise cancelling, 30-hour battery, Multipoint connection, Hi-Res Audio, Speak-to-Chat, Auto NC Optimizer.",
              26990, 34990, 85, "Sony", "SNY-WH1000XM5-BLK", c, true, 4.8, 3421, "sony,headphones,anc,wireless",
              "https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=600"),

            p("Apple AirPods Pro 2nd Gen (USB-C)",
              "Active Noise Cancellation, Adaptive Audio, Transparency mode, Personalized Spatial Audio, H2 chip, 30-hour total battery.",
              24900, 26900, 120, "Apple", "APL-APP2-USBC", c, true, 4.8, 5432, "apple,airpods,anc,wireless",
              "https://images.unsplash.com/photo-1606220945770-b5b6c2c55bf1?w=600"),

            p("Apple AirPods 4",
              "Open-ear design, Active Noise Cancellation, Adaptive Audio, Apple H2 chip, 30h battery, USB-C charging case.",
              17900, 19900, 150, "Apple", "APL-AP4-ANC", c, false, 4.6, 2341, "apple,airpods,wireless,earbuds",
              "https://images.unsplash.com/photo-1606220945770-b5b6c2c55bf1?w=600"),

            p("Samsung Galaxy Buds3 Pro",
              "ANC with intelligent ambient sound, hi-fi 24-bit audio, Blade Lite open-type design, 6+18h battery, IP57.",
              17999, 22999, 90, "Samsung", "SAM-GB3P", c, false, 4.5, 876, "samsung,earbuds,anc,wireless",
              "https://images.unsplash.com/photo-1590658268037-6bf12165a8df?w=600"),

            p("Sony WF-1000XM5 Earbuds",
              "Best-in-class ANC for earbuds, 8-hour battery (24h with case), multipoint, Hi-Res Audio Wireless, DSEE Extreme.",
              21990, 27990, 75, "Sony", "SNY-WF1000XM5", c, true, 4.7, 1234, "sony,earbuds,anc,wireless",
              "https://images.unsplash.com/photo-1590658268037-6bf12165a8df?w=600"),

            p("JBL Charge 5 Bluetooth Speaker",
              "30W RMS output, IP67 waterproof + dustproof, 20h battery, PartyBoost, USB-A charging out, deep bass radiators.",
              13999, 17999, 110, "JBL", "JBL-CHG5-BLK", c, false, 4.6, 2341, "jbl,speaker,bluetooth,waterproof",
              "https://images.unsplash.com/photo-1608043152269-423dbba4e7e1?w=600"),

            p("Bose QuietComfort 45",
              "World-class noise cancellation, 24-hour battery, Aware Mode, balanced audio, foldable, USB-C, comfortable ear cushions.",
              24990, 32990, 55, "Bose", "BOSE-QC45-BLK", c, false, 4.7, 1876, "bose,headphones,anc,wireless",
              "https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=600"),

            p("boAt Rockerz 550 ANC",
              "45mm titanium drivers, ANC up to 35dB, 20-hour battery, BT 5.3, foldable design, voice assistant, fast charging.",
              2499, 4999, 300, "boAt", "BOAT-RKZ550-ANC", c, false, 4.1, 8765, "boat,headphones,anc,budget",
              "https://images.unsplash.com/photo-1546435770-a3e736c5c67a?w=600"),

            // ── Smartwatches ──
            p("Apple Watch Series 9 GPS+Cellular 45mm",
              "Always-On Retina display, S9 chip, Double Tap gesture, Blood Oxygen sensor, ECG, Crash Detection, 18h battery.",
              48900, 53900, 60, "Apple", "APL-WS9-45-CEL", c, true, 4.8, 2341, "apple,watch,smartwatch,health",
              "https://images.unsplash.com/photo-1434493789847-2f02dc6ca35d?w=600"),

            p("Samsung Galaxy Watch 7 44mm",
              "1.5\" AMOLED 480×480, BioActive Sensor (ECG + BIA + Blood Glucose tracking), 40h battery, Exynos W1000, LTE.",
              32999, 38999, 70, "Samsung", "SAM-GW7-44", c, true, 4.6, 987, "samsung,watch,smartwatch,health",
              "https://images.unsplash.com/photo-1523275335684-37898b6baf30?w=600"),

            p("Garmin Fenix 7X Pro Solar",
              "Largest Solar-charging display, multi-band GPS, 37-day battery, mapping, heart rate, SpO2, incident detection, sapphire glass.",
              89990, 99990, 20, "Garmin", "GRM-FNX7X-SOL", c, true, 4.9, 456, "garmin,smartwatch,gps,outdoor",
              "https://images.unsplash.com/photo-1523275335684-37898b6baf30?w=600"),

            p("Fitbit Charge 6",
              "Built-in GPS, continuous heart rate, ECG, SpO2, skin temperature, 7-day battery, Google Maps, YouTube Music.",
              13999, 17499, 90, "Fitbit", "FBT-CHG6-BLK", c, false, 4.3, 1543, "fitbit,fitness,tracker,health",
              "https://images.unsplash.com/photo-1434493789847-2f02dc6ca35d?w=600"),

            p("Noise ColorFit Ultra 3",
              "1.96\" AMOLED curved display, Always-on, Bluetooth calling, SpO2 + HR, 7-day battery, 100+ sport modes.",
              3499, 7999, 250, "Noise", "NSE-CFU3-BLK", c, false, 4.0, 4321, "noise,smartwatch,budget,india",
              "https://images.unsplash.com/photo-1523275335684-37898b6baf30?w=600"),

            // ── Tablets ──
            p("Apple iPad Pro 12.9\" M4 Wi-Fi 256GB",
              "Ultra Retina XDR tandem OLED, M4 chip, Apple Pencil Pro support, Magic Keyboard, thinnest Apple product ever.",
              119900, 134900, 25, "Apple", "APL-IPADPRO13-M4", c, true, 4.9, 567, "apple,ipad,tablet,m4",
              "https://images.unsplash.com/photo-1544244015-0df4b3ffc6b0?w=600"),

            p("Samsung Galaxy Tab S9 Ultra 5G 256GB",
              "14.6\" Dynamic AMOLED 2X 120Hz, Snapdragon 8 Gen 2, S Pen included, 12GB RAM, IP68, 11200mAh.",
              104999, 119999, 18, "Samsung", "SAM-TABS9U-5G", c, true, 4.7, 345, "samsung,tablet,android,spen",
              "https://images.unsplash.com/photo-1561154464-82e9adf32764?w=600"),

            p("Apple iPad Air 11\" M2 128GB",
              "11\" Liquid Retina display, M2 chip, USB-C, landscape front camera, Apple Pencil Pro, Magic Keyboard compatible.",
              74900, 84900, 40, "Apple", "APL-IPADAIR11-M2", c, false, 4.7, 432, "apple,ipad,tablet",
              "https://images.unsplash.com/photo-1544244015-0df4b3ffc6b0?w=600"),

            p("Lenovo Tab P12 Pro 5G",
              "12.6\" AMOLED 120Hz 2K+, Snapdragon 870, 8GB RAM, 256GB, JBL quad speakers, stylus included, 10200mAh.",
              54999, 64999, 28, "Lenovo", "LNV-TABP12P-5G", c, false, 4.4, 234, "lenovo,tablet,android",
              "https://images.unsplash.com/photo-1561154464-82e9adf32764?w=600"),

            // ── Cameras ──
            p("Sony Alpha a7 IV Full-Frame Mirrorless",
              "33MP Exmor R BSI CMOS, BIONZ XR processor, 4K60 video, 10fps burst, real-time tracking AF, 5-axis IBIS, weather-sealed.",
              259990, 279990, 10, "Sony", "SNY-A7IV-BODY", c, true, 4.9, 234, "sony,camera,mirrorless,fullframe",
              "https://images.unsplash.com/photo-1516035069371-29a1b244cc32?w=600"),

            p("Canon EOS R6 Mark II",
              "24.2MP Full-Frame CMOS, DIGIC X, 40fps burst, 4K60 RAW video, subject-tracking AF, 5-axis IBIS, dual card slots.",
              239990, 254990, 8, "Canon", "CAN-R6MII-BODY", c, true, 4.8, 178, "canon,camera,mirrorless,fullframe",
              "https://images.unsplash.com/photo-1516035069371-29a1b244cc32?w=600"),

            p("GoPro HERO12 Black",
              "5.3K60 video, 27MP photo, HyperSmooth 6.0, Max Lens Mod Ultra, HDR, waterproof to 10m, Volta battery grip.",
              39999, 49999, 60, "GoPro", "GOPRO-HERO12-BLK", c, false, 4.6, 876, "gopro,action,camera,waterproof",
              "https://images.unsplash.com/photo-1526170375885-4d8ecf77b99f?w=600"),

            p("DJI Osmo Pocket 3",
              "1\" CMOS sensor, 4K120fps, 3-axis gimbal, 2\" OLED touchscreen, 166° ultra-wide, ActiveTrack 6.0, 166-min battery.",
              44990, 54990, 35, "DJI", "DJI-OSMO-PCK3", c, true, 4.8, 432, "dji,camera,gimbal,vlog",
              "https://images.unsplash.com/photo-1526170375885-4d8ecf77b99f?w=600"),

            // ── Accessories & More ──
            p("Apple MacBook Air 13\" M3",
              "13.6\" Liquid Retina display, M3 chip (8-core CPU, 8-core GPU), 16GB unified RAM, 512GB SSD, MagSafe, 18h battery.",
              114900, 124900, 50, "Apple", "APL-MBA13-M3-16", c, false, 4.8, 1234, "apple,macbook,laptop,m3",
              "https://images.unsplash.com/photo-1517336714731-489689fd1ca8?w=600"),

            p("Anker 737 Power Bank 24000mAh",
              "24000mAh, 140W max output, 3-port (2×USB-C + USB-A), OLED display, fast charges iPhone 15 to 50% in 30 min.",
              8999, 12999, 180, "Anker", "ANKR-737-24K", c, false, 4.7, 2341, "anker,powerbank,charging,travel",
              "https://images.unsplash.com/photo-1625591342274-013866180fb5?w=600"),

            p("Logitech MX Master 3S Wireless Mouse",
              "8000 DPI MagSpeed electromagnetic scroll, 7 programmable buttons, USB-C, 70-day battery, ergonomic, silent clicks.",
              9495, 12495, 150, "Logitech", "LOG-MXM3S-GRY", c, false, 4.8, 3421, "logitech,mouse,wireless,work",
              "https://images.unsplash.com/photo-1527864550417-7fd91fc51a46?w=600"),

            p("Keychron Q1 Pro Wireless Mechanical Keyboard",
              "75% layout, QMK/VIA, hot-swappable, RGB backlight, CNC aluminium, gasket mount, Bluetooth 5.1 + USB-C.",
              14999, 19999, 60, "Keychron", "KEY-Q1PRO-RGB", c, false, 4.8, 765, "keychron,keyboard,mechanical,wireless",
              "https://images.unsplash.com/photo-1541140532154-b024d705b90a?w=600"),

            p("Samsung 49\" Odyssey OLED G9 Curved Monitor",
              "49\" DQHD OLED 240Hz, 0.03ms response, 99% DCI-P3, HDR True Black 400, HDMI 2.1, USB-C 90W, KVM switch.",
              159990, 184990, 5, "Samsung", "SAM-G9-OLED49", c, true, 4.9, 123, "samsung,monitor,gaming,ultrawide",
              "https://images.unsplash.com/photo-1527443224154-c4a3942d3acf?w=600"),

            p("LG 27\" UltraFine 4K IPS Monitor",
              "27\" IPS 4K 60Hz, DCI-P3 95%, USB-C 90W Thunderbolt, built-in speakers, height-adjustable stand, Ergo stand.",
              54990, 64990, 40, "LG", "LG-27UFK3-BLK", c, false, 4.6, 432, "lg,monitor,4k,usbc",
              "https://images.unsplash.com/photo-1527443224154-c4a3942d3acf?w=600"),

            p("Seagate Backup Plus 4TB External HDD",
              "4TB portable storage, USB 3.0, compatible with Mac & Windows, includes 2 years Mylio Photos + 4 months Adobe CC.",
              7499, 9999, 200, "Seagate", "SEA-BU4TB-BLU", c, false, 4.4, 1234, "seagate,storage,hdd,backup",
              "https://images.unsplash.com/photo-1531492746076-161ca9bcad58?w=600"),

            p("Samsung 990 Pro 2TB NVMe SSD",
              "PCIe 4.0 NVMe, sequential read 7450 MB/s, write 6900 MB/s, 1800 TBW, thermal control, PS5 compatible.",
              14999, 19999, 120, "Samsung", "SAM-990PRO-2TB", c, false, 4.9, 876, "samsung,ssd,nvme,storage",
              "https://images.unsplash.com/photo-1531492746076-161ca9bcad58?w=600"),

            p("TP-Link Deco BE85 Wi-Fi 7 Mesh System (3-pack)",
              "Wi-Fi 7 BE22000, tri-band, 4× 10G ports, covers 700 sq.m., works as router + mesh, WPA3, seamless roaming.",
              44999, 54999, 30, "TP-Link", "TPL-DECO-BE85-3P", c, false, 4.7, 234, "tplink,wifi,router,mesh",
              "https://images.unsplash.com/photo-1558618666-fcd25c85cd64?w=600"),

            p("Nvidia RTX 4090 24GB GPU",
              "Ada Lovelace architecture, 24GB GDDR6X, 4K & 8K gaming, DLSS 3.5, RTX 4090 — the fastest consumer GPU.",
              159990, 179990, 8, "Nvidia", "NV-RTX4090-24G", c, true, 4.9, 345, "nvidia,gpu,gaming,rtx",
              "https://images.unsplash.com/photo-1591488320449-011701bb6704?w=600"),

            p("AMD Ryzen 9 7950X Processor",
              "16 cores / 32 threads, 5.7GHz boost, 80MB cache, PCIe 5.0, DDR5 support, AM5 socket, 170W TDP.",
              44999, 54999, 25, "AMD", "AMD-R9-7950X", c, false, 4.8, 178, "amd,ryzen,cpu,processor",
              "https://images.unsplash.com/photo-1591488320449-011701bb6704?w=600"),

            p("Amazon Echo Show 10 (3rd Gen)",
              "10.1\" HD screen that moves to face you, built-in Zigbee hub, 5MP camera, Alexa, Netflix/Prime Video, 13MP camera.",
              24999, 29999, 55, "Amazon", "AMZ-ECHO-SHOW10", c, false, 4.3, 876, "amazon,echo,alexa,smarthome",
              "https://images.unsplash.com/photo-1558618666-fcd25c85cd64?w=600"),

            p("Apple TV 4K (3rd Gen) Wi-Fi+Ethernet 128GB",
              "A15 Bionic chip, 4K HDR 120fps, Dolby Vision + Dolby Atmos, HDMI 2.1, Thread, Siri Remote with IR.",
              19900, 21900, 80, "Apple", "APL-ATV4K-128", c, false, 4.6, 654, "apple,tv,streaming,4k",
              "https://images.unsplash.com/photo-1562184552-997c461abbe6?w=600"),

            p("Nintendo Switch OLED",
              "7\" OLED screen, 64GB internal, enhanced audio, wide adjustable stand, wired LAN port, Joy-Con controllers.",
              29999, 34999, 70, "Nintendo", "NTD-SW-OLED-WHT", c, true, 4.8, 2341, "nintendo,switch,gaming,console",
              "https://images.unsplash.com/photo-1578303512597-81e6cc155b3e?w=600"),

            p("PlayStation 5 Slim Disc Edition",
              "Custom AMD Zen 2 + RDNA 2, 825GB SSD, 4K 120fps, ray tracing, DualSense haptic controller, 3D audio.",
              54990, 59990, 30, "Sony", "SNY-PS5-SLIM-DISC", c, true, 4.9, 3421, "sony,ps5,gaming,console",
              "https://images.unsplash.com/photo-1606813907291-d86efa9b94db?w=600"),

            p("Xbox Series X 1TB",
              "Custom AMD processor, 4K 120fps, Quick Resume, 12TFLOPS GPU, 1TB NVMe SSD, Game Pass Ultimate compatible.",
              52990, 55990, 28, "Microsoft", "MS-XBSX-1TB", c, true, 4.7, 1987, "microsoft,xbox,gaming,console",
              "https://images.unsplash.com/photo-1606813907291-d86efa9b94db?w=600")
        );
        productRepository.saveAll(products);
        log.info("Electronics: {} products saved", products.size());
    }

    // ─────────────────────────────────────────────
    //  FASHION  (55 products)
    // ─────────────────────────────────────────────
    private void seedFashion(Category c) {
        List<Product> products = List.of(
            // ── Shoes ──
            p("Nike Air Max 270 React",
              "Men's lifestyle shoe with full-length React foam and large Max Air unit in heel. Lightweight mesh upper, flexible rubber outsole.",
              10995, 13995, 120, "Nike", "NK-AM270R-BLK-10", c, true, 4.6, 3241, "nike,shoes,airmax,mens",
              "https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=600"),

            p("Nike Air Force 1 '07 Low",
              "Classic leather upper, encapsulated Nike Air sole unit, perforated toe box for ventilation. The sneaker that started it all.",
              7495, 8995, 150, "Nike", "NK-AF1-WHT-9", c, true, 4.7, 5432, "nike,shoes,airforce1,classic",
              "https://images.unsplash.com/photo-1600269452121-4f2416e55c28?w=600"),

            p("Adidas Ultraboost 24",
              "Primeknit+ upper, Continental rubber outsole, full-length Boost midsole for maximum energy return. Running performance.",
              17999, 22999, 90, "Adidas", "ADI-UB24-WHT-9", c, true, 4.6, 2341, "adidas,running,boost,shoes",
              "https://images.unsplash.com/photo-1606107557195-0e29a4b5b4aa?w=600"),

            p("Adidas Stan Smith Lux",
              "Premium leather upper, Lux detailing, serrated 3-Stripes, cushioned Cloudfoam sole. Elevated streetwear staple.",
              8999, 11999, 100, "Adidas", "ADI-SSM-LUX-WHT", c, false, 4.5, 1876, "adidas,stansmith,casual,shoes",
              "https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=600"),

            p("Converse Chuck Taylor All Star High",
              "Canvas upper, rubber toe cap and sole, OrthoLite insole, high-top silhouette. Timeless American icon since 1917.",
              4995, 6495, 200, "Converse", "CONV-CT-HIGH-BLK-8", c, false, 4.5, 4321, "converse,hightop,casual,shoes",
              "https://images.unsplash.com/photo-1600269452121-4f2416e55c28?w=600"),

            p("New Balance 990v6 Made in USA",
              "Premium ENCAP midsole, pigskin + mesh upper, USA handcrafted, 24.5mm heel drop, versatile daily runner.",
              19999, 24999, 40, "New Balance", "NB-990V6-GRY-9", c, false, 4.8, 765, "newbalance,running,usa,shoes",
              "https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=600"),

            p("Puma Suede Classic XXI",
              "Suede leather upper, rubber sole, T-toe overlay, ankle padding, classic archive silhouette from 1968.",
              6999, 9499, 130, "Puma", "PUM-SUD-XXI-BLK-9", c, false, 4.4, 2341, "puma,suede,casual,shoes",
              "https://images.unsplash.com/photo-1584735175315-9d5df23be620?w=600"),

            p("Skechers D'Lites Chunky Sole",
              "Chunky platform sole, air-cooled memory foam insole, synthetic leather upper, lace-up, retro 90s aesthetic.",
              4999, 7999, 160, "Skechers", "SKE-DLIT-WHT-7", c, false, 4.3, 3456, "skechers,casual,womens,shoes",
              "https://images.unsplash.com/photo-1562183241-b937e9102303?w=600"),

            p("Red Tape Formal Oxford Shoes",
              "Genuine leather upper, brogue detailing, cushioned insole, TPU anti-skid outsole. Premium office footwear.",
              3499, 5999, 200, "Red Tape", "RT-OXF-TAN-9", c, false, 4.2, 1234, "redtape,formal,office,shoes",
              "https://images.unsplash.com/photo-1449505278894-297fdb3edbc1?w=600"),

            p("Crocs Classic Clog",
              "Iconic foam clog, Croslite material, ventilation ports, lightweight, odour resistant, 13 colour options.",
              3495, 4995, 300, "Crocs", "CROCS-CLOG-NAV-M10", c, false, 4.4, 6789, "crocs,clog,casual,unisex",
              "https://images.unsplash.com/photo-1562183241-b937e9102303?w=600"),

            // ── Men's Clothing ──
            p("Levi's 511 Slim Fit Stretch Jeans",
              "93% cotton 4% elastane, sits below waist, slim from hip to ankle, 5-pocket styling. Most versatile slim fit.",
              3299, 4999, 180, "Levi's", "LVS-511-DBLU-32", c, false, 4.4, 5432, "levis,jeans,slim,mens",
              "https://images.unsplash.com/photo-1542272604-787c3835535d?w=600"),

            p("Allen Solly Regular Fit Check Shirt",
              "100% cotton, spread collar, regular fit, full sleeves, contrast checks. Machine washable office-to-casual shirt.",
              1799, 2999, 300, "Allen Solly", "AS-CHK-BLU-M", c, false, 4.3, 2341, "allensolly,shirt,formal,mens",
              "https://images.unsplash.com/photo-1596755094514-f87e34085b2c?w=600"),

            p("H&M Premium Cotton Hoodie",
              "Heavy 370gsm cotton fleece, oversized fit, kangaroo pocket, ribbed cuffs and hem, sustainable material.",
              2499, 3499, 200, "H&M", "HM-HOOD-GRY-L", c, false, 4.3, 1876, "hm,hoodie,casual,mens",
              "https://images.unsplash.com/photo-1556821840-3a63f15732ce?w=600"),

            p("US Polo Assn. Classic Polo T-Shirt",
              "100% pique cotton, iconic pony embroidery, ribbed collar and cuffs, straight hem, 6 colours. Timeless polo.",
              1299, 2299, 400, "US Polo Assn.", "USPA-POLO-WHT-M", c, false, 4.2, 4321, "uspolo,polo,casual,mens",
              "https://images.unsplash.com/photo-1576566588028-4147f3842f27?w=600"),

            p("Mufti Slim Fit Chinos",
              "98% cotton, slim fit, stretch waistband, flat-front, ankle length, khaki. Smart-casual wardrobe essential.",
              2499, 3999, 150, "Mufti", "MFT-CHN-KHK-32", c, false, 4.1, 876, "mufti,chinos,casual,mens",
              "https://images.unsplash.com/photo-1624378441864-6eda7eac51cb?w=600"),

            p("Peter England Slim Fit Blazer",
              "Viscose-polyester blend, single breasted, notch lapel, slim cut, 2-button, patch pockets, lined interior.",
              4999, 8999, 80, "Peter England", "PE-BLZR-NVY-40", c, true, 4.5, 543, "peterengland,blazer,formal,mens",
              "https://images.unsplash.com/photo-1507679799987-c73779587ccf?w=600"),

            p("Woodland Trekking Cargo Pants",
              "Heavy-duty cotton canvas, multiple zip pockets, adjustable waistband, reinforced knees, straight leg. Outdoor ready.",
              2999, 4499, 120, "Woodland", "WD-CRG-OLV-34", c, false, 4.3, 765, "woodland,cargo,outdoor,mens",
              "https://images.unsplash.com/photo-1624378441864-6eda7eac51cb?w=600"),

            p("Wrangler Regular Fit Denim Jacket",
              "100% cotton denim, classic western yoke, chest pockets with snap buttons, adjustable side tabs. Heritage style.",
              3499, 5499, 90, "Wrangler", "WRN-DNM-JKT-BLU-M", c, false, 4.4, 1234, "wrangler,denim,jacket,mens",
              "https://images.unsplash.com/photo-1544441893-675973e31985?w=600"),

            // ── Women's Clothing ──
            p("Zara Floral Midi Dress",
              "Flowy chiffon fabric, V-neckline, flutter sleeves, midi length, all-over floral print, invisible back zipper.",
              3990, 5990, 120, "Zara", "ZRA-FLR-MDI-M", c, true, 4.5, 2341, "zara,dress,midi,womens",
              "https://images.unsplash.com/photo-1572804013309-59a88b7e92f1?w=600"),

            p("H&M Ribbed Turtleneck Top",
              "Soft ribbed jersey, fitted silhouette, high neck, long sleeves. Minimalist essential, 6 colour options.",
              1299, 1999, 250, "H&M", "HM-RIB-TRTL-BLK-S", c, false, 4.2, 1876, "hm,turtleneck,tops,womens",
              "https://images.unsplash.com/photo-1539109136881-3be0616acf4b?w=600"),

            p("W Ethnic Anarkali Kurta Set",
              "Pure cotton anarkali, zari border embroidery, matching palazzo and dupatta, block print, dry clean only.",
              2999, 4999, 100, "W", "W-ANK-KRT-ROSE-M", c, true, 4.6, 3456, "w,kurta,ethnic,womens,india",
              "https://images.unsplash.com/photo-1583391733956-3750e0ff4e8b?w=600"),

            p("Biba Embroidered Kurti",
              "Cotton blend, mandarin collar, 3/4 sleeve, side slits, intricate thread embroidery, straight fit, kurta.",
              1599, 2799, 200, "Biba", "BIBA-EMB-KRT-BLU-M", c, false, 4.4, 2341, "biba,kurti,ethnic,womens",
              "https://images.unsplash.com/photo-1583391733956-3750e0ff4e8b?w=600"),

            p("AND Studio Palazzo Set",
              "Georgette top + palazzo pants, 3/4 sleeves, flared pants, contrast piping, semi-formal Indian ethnic wear.",
              3499, 5499, 80, "AND Studio", "AND-PAL-SET-GRN-M", c, false, 4.3, 987, "and,palazzo,ethnic,womens",
              "https://images.unsplash.com/photo-1541101767792-f9b2b1c4f127?w=600"),

            p("Vero Moda High-Waist Skinny Jeans",
              "93% cotton, high-waisted, ankle length, sculpting fit, 5 pockets, dark blue wash. All-day comfort denim.",
              2499, 3999, 140, "Vero Moda", "VM-HW-SKIN-DBL-28", c, false, 4.3, 1543, "veromoda,jeans,skinny,womens",
              "https://images.unsplash.com/photo-1541101767792-f9b2b1c4f127?w=600"),

            p("Nike Women's Pro Training Tights",
              "Dri-FIT fabric, 78% polyester 22% elastane, high-rise waist, side pockets, 7/8 length. Gym to street.",
              3495, 4995, 160, "Nike", "NK-PRO-TGHT-BLK-M", c, false, 4.5, 2341, "nike,tights,training,womens",
              "https://images.unsplash.com/photo-1506629082955-511b1aa562c8?w=600"),

            p("Fabindia Block Print Cotton Saree",
              "Handwoven cotton, vegetable block print, 5.5m saree + 0.8m blouse piece, machine washable, fair-trade crafted.",
              3499, 5499, 60, "Fabindia", "FAB-BLK-SAREE-YEL", c, true, 4.7, 876, "fabindia,saree,ethnic,cotton,india",
              "https://images.unsplash.com/photo-1583391733956-3750e0ff4e8b?w=600"),

            p("Marks & Spencer Cotton Lingerie Set",
              "Non-padded underwired bra + matching bikini brief, soft cotton, floral lace trim, T-shirt bra fit.",
              1699, 2499, 200, "Marks & Spencer", "MAS-LING-SET-BLK-34B", c, false, 4.3, 1234, "marks,lingerie,comfort,womens",
              "https://images.unsplash.com/photo-1557180295-76eee20ae8aa?w=600"),

            // ── Accessories ──
            p("Ray-Ban Wayfarer Classic Sunglasses",
              "Acetate frame, G-15 green glass lenses, UV400 protection, 50mm lens width, iconic since 1952.",
              7490, 9990, 100, "Ray-Ban", "RB-WAYFARER-BLK-50", c, true, 4.7, 3456, "rayban,sunglasses,wayfarer,unisex",
              "https://images.unsplash.com/photo-1572635196237-14b3f281503f?w=600"),

            p("Fossil Gen 6 Smartwatch 44mm",
              "1.28\" AMOLED, Snapdragon W4100+, heart rate, SpO2, GPS, Google Pay, 24h battery, stainless steel case.",
              17995, 24995, 55, "Fossil", "FSL-GEN6-BLK-44", c, false, 4.3, 876, "fossil,smartwatch,fashion,watch",
              "https://images.unsplash.com/photo-1523275335684-37898b6baf30?w=600"),

            p("Tommy Hilfiger Leather Belt",
              "Full-grain leather, antique-gold plated pin buckle, Tommy Flag embossed, 3.5cm width, sizes 32–44.",
              2499, 3499, 180, "Tommy Hilfiger", "TH-BELT-BRN-34", c, false, 4.5, 1234, "tommy,belt,leather,mens",
              "https://images.unsplash.com/photo-1553532434-5ab5b6b84993?w=600"),

            p("Hidesign Classic Leather Handbag",
              "Full-grain vegetable tanned leather, brass hardware, 3 compartments, zip + snap closure, shoulder strap.",
              6999, 9999, 70, "Hidesign", "HDG-HNDBG-TAN", c, true, 4.6, 765, "hidesign,handbag,leather,womens",
              "https://images.unsplash.com/photo-1548036328-c9fa89d128fa?w=600"),

            p("Wildcraft Laptop Backpack 30L",
              "30L capacity, padded 15.6\" laptop sleeve, water-resistant 600D polyester, organiser panel, ergonomic back.",
              2499, 3999, 250, "Wildcraft", "WC-BKPK-30L-BLK", c, false, 4.3, 2341, "wildcraft,backpack,laptop,travel",
              "https://images.unsplash.com/photo-1553062407-98eeb64c6a62?w=600"),

            p("Casio G-Shock GA-2100 Series",
              "Shock resistant, 200m water resistant, world time 31 zones, stopwatch, countdown timer, thin carbon-core guard.",
              8995, 11995, 120, "Casio", "CSO-GSHK-GA2100-BLK", c, true, 4.7, 4321, "casio,gshock,watch,sports",
              "https://images.unsplash.com/photo-1523275335684-37898b6baf30?w=600"),

            p("Titan Edge Slimmest Quartz Watch",
              "1.5mm thick (world's slimmest), titanium case, sapphire crystal glass, date display, 3-year battery, elegant.",
              12995, 17995, 50, "Titan", "TTN-EDGE-SLIM-SLV", c, false, 4.6, 876, "titan,watch,slim,formal",
              "https://images.unsplash.com/photo-1523275335684-37898b6baf30?w=600"),

            p("Peter England Bifold Leather Wallet",
              "Genuine cow leather, RFID blocking, 8 card slots, ID window, 2 currency compartments, gift box included.",
              999, 1999, 400, "Peter England", "PE-WLT-BRN-BFD", c, false, 4.2, 3456, "peterengland,wallet,leather,mens",
              "https://images.unsplash.com/photo-1553062407-98eeb64c6a62?w=600"),

            // ── Kids ──
            p("H&M Kids Organic Cotton T-Shirt Pack (5-piece)",
              "100% GOTS organic cotton, ribbed crew neck, short sleeves, easy-care, ages 2–12, 5 essential colours.",
              1499, 2499, 300, "H&M", "HM-KIDS-ORG-5PK-5Y", c, false, 4.4, 1876, "hm,kids,organic,cotton,tshirt",
              "https://images.unsplash.com/photo-1519238263530-99bdd11df2ea?w=600"),

            p("Nike Kids Air Max 270 (GS)",
              "Grade School size, full-length React foam, Max Air heel unit, mesh upper, rubber outsole, sizes 3Y–7Y.",
              7495, 9495, 80, "Nike", "NK-AM270-GS-BLK-5Y", c, false, 4.6, 987, "nike,kids,shoes,airmax",
              "https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=600"),

            p("Biba Girls Embroidered Sharara Set",
              "Cotton blend, mirror embroidery, elasticated waist, dupatta included, festive wear, ages 4–14.",
              1999, 3499, 100, "Biba", "BIBA-SHRR-GRL-GRN-8", c, false, 4.5, 543, "biba,kids,ethnic,girls,festive",
              "https://images.unsplash.com/photo-1519238263530-99bdd11df2ea?w=600"),

            p("Adidas Kids Trefoil Hoodie",
              "French terry, trefoil logo, kangaroo pocket, ribbed cuffs, organic cotton blend, ages 4–14.",
              2999, 3999, 120, "Adidas", "ADI-KHOOD-BLK-8Y", c, false, 4.4, 765, "adidas,kids,hoodie,casual",
              "https://images.unsplash.com/photo-1519238263530-99bdd11df2ea?w=600"),

            // ── More Men ──
            p("Raymond Premium Wool Suit",
              "Italian wool blend, slim fit 2-piece, notch lapel, full canvas construction, 2-button, dry clean. Wedding/office.",
              14999, 24999, 30, "Raymond", "RMD-SUIT-NVY-40", c, true, 4.7, 432, "raymond,suit,formal,mens,wedding",
              "https://images.unsplash.com/photo-1507679799987-c73779587ccf?w=600"),

            p("Jockey Men's Trunk Pack (3-piece)",
              "95% cotton 5% elastane, elasticated waistband, no-ride-up design, moisture management, sizes S–XXL.",
              799, 1299, 600, "Jockey", "JOC-TRK-3P-BLK-M", c, false, 4.5, 8765, "jockey,underwear,men,cotton",
              "https://images.unsplash.com/photo-1576566588028-4147f3842f27?w=600"),

            p("Fastrack Analog Chronograph Watch",
              "42mm case, day-date display, 3ATM water resist, stainless steel strap, quartz movement, mineral crystal.",
              2995, 4995, 180, "Fastrack", "FST-CHR-BLK-42", c, false, 4.1, 2341, "fastrack,watch,chronograph,mens",
              "https://images.unsplash.com/photo-1523275335684-37898b6baf30?w=600"),

            p("Puma Men's Active Polo T-Shirt",
              "dryCELL moisture-wicking, contrast tipping on collar and sleeve, jacquard texture, 100% polyester.",
              1499, 2499, 300, "Puma", "PUM-POLO-BLK-M", c, false, 4.2, 1234, "puma,polo,sports,mens",
              "https://images.unsplash.com/photo-1576566588028-4147f3842f27?w=600"),

            p("Van Heusen Formal Trousers",
              "Cotton twill, flat front, mid-rise, slim fit, pressed crease, side pockets, belt loops. Premium office wear.",
              2499, 3999, 150, "Van Heusen", "VH-TRS-NVY-32", c, false, 4.3, 987, "vanheusen,trousers,formal,mens",
              "https://images.unsplash.com/photo-1624378441864-6eda7eac51cb?w=600"),

            p("Arrow Regular Fit Formal Shirt (Pack of 3)",
              "100% cotton, spread collar, regular fit, full sleeves, 3-shirt value pack (white, light blue, stripes).",
              2999, 4999, 200, "Arrow", "ARW-FRM-3PK-M", c, false, 4.4, 2341, "arrow,shirt,formal,mens,pack",
              "https://images.unsplash.com/photo-1596755094514-f87e34085b2c?w=600"),

            p("United Colors of Benetton UCB Hoodie Zip",
              "Heavy French terry, full-zip, kangaroo pockets, UCB embroidered logo, regular fit, 6 colours.",
              2999, 4499, 160, "UCB", "UCB-ZIP-HOOD-BLU-M", c, false, 4.2, 1543, "ucb,hoodie,zip,casual,mens",
              "https://images.unsplash.com/photo-1556821840-3a63f15732ce?w=600"),

            p("Woodland Waterproof Leather Boots",
              "Full-grain waterproof leather, Gore-Tex lining, Vibram outsole, ankle support, steel shank. All-terrain.",
              6999, 9999, 70, "Woodland", "WD-BOOT-BRN-9", c, true, 4.6, 1234, "woodland,boots,waterproof,mens",
              "https://images.unsplash.com/photo-1549298916-b41d501d3772?w=600"),

            // ── Women fashion continued ──
            p("Anouk Designer Saree",
              "Net fabric, embroidered border, sequin work, with blouse piece. Occasions: cocktail, wedding, festival.",
              4999, 8999, 40, "Anouk", "ANK-SAR-SEQ-RED", c, true, 4.6, 543, "anouk,saree,designer,womens",
              "https://images.unsplash.com/photo-1583391733956-3750e0ff4e8b?w=600"),

            p("Lakme Eyeconic Kajal (Set of 3)",
              "Intense black pigment, 8-hour longevity, smudge-proof after setting, ophthalmologically tested, vegan.",
              699, 1199, 500, "Lakme", "LAK-KAJ-3PK-BLK", c, false, 4.3, 4321, "lakme,kajal,makeup,eyes",
              "https://images.unsplash.com/photo-1512207736890-6ffed8a84e8d?w=600"),

            p("Nykaa Cosmetics Matte to Last Liquid Lipstick",
              "High-pigment matte finish, 6-hour wear, non-drying formula, 24 shades, vitamin E enriched, cruelty-free.",
              599, 799, 600, "Nykaa", "NYK-LIP-MATTE-RED", c, false, 4.4, 3456, "nykaa,lipstick,makeup,matte",
              "https://images.unsplash.com/photo-1512207736890-6ffed8a84e8d?w=600"),

            p("Forest Essentials Body Moisturiser",
              "Ayurvedic formulation, Tejus Kumara + saffron, deep hydration, no parabens/sulfates, luxury skincare.",
              1850, 2500, 150, "Forest Essentials", "FE-BDYM-SAF-200ML", c, false, 4.7, 876, "forestessentials,skincare,ayurveda,luxury",
              "https://images.unsplash.com/photo-1556228720-195a672e8a03?w=600"),

            p("Nike Women's Windrunner Jacket",
              "Lightweight ripstop shell, DWR coating, Dri-FIT lining, packable, reflective details, media pocket.",
              6495, 8995, 80, "Nike", "NK-WNR-JKT-WHT-M", c, true, 4.5, 1234, "nike,jacket,windrunner,womens",
              "https://images.unsplash.com/photo-1544441893-675973e31985?w=600"),

            p("Baggit Printed Backpack",
              "Vegan leather, printed canvas, multiple compartments, padded laptop sleeve 13\", Instagram-worthy design.",
              2999, 4499, 120, "Baggit", "BGT-BKPK-PRNT-MLT", c, false, 4.2, 1876, "baggit,backpack,vegan,womens",
              "https://images.unsplash.com/photo-1553062407-98eeb64c6a62?w=600")
        );
        productRepository.saveAll(products);
        log.info("Fashion: {} products saved", products.size());
    }

    // ─────────────────────────────────────────────
    //  HOME & LIVING  (52 products)
    // ─────────────────────────────────────────────
    private void seedHomeLiving(Category c) {
        List<Product> products = List.of(
            // ── Kitchen Appliances ──
            p("Instant Pot Duo 7-in-1 Electric Pressure Cooker 6L",
              "Pressure cooker, slow cooker, rice cooker, steamer, sauté, yogurt maker and warmer all in one. 13 smart programs.",
              7999, 11999, 85, "Instant Pot", "IP-DUO-7IN1-6L", c, true, 4.7, 5432, "instantpot,pressurecooker,kitchen",
              "https://images.unsplash.com/photo-1585515320310-259814833e62?w=600"),

            p("Philips Airfryer XXL HD9860",
              "7L capacity, 1500W, Rapid Air technology, Fat Removal Technology, 7 pre-set programs, digital display, dishwasher safe.",
              12995, 17995, 70, "Philips", "PHL-AF-XXL-HD9860", c, true, 4.6, 3421, "philips,airfryer,kitchen,healthy",
              "https://images.unsplash.com/photo-1556909114-f6e7ad7d3136?w=600"),

            p("Bajaj Majesty 1000W Mixer Grinder",
              "1000W motor, 3 stainless steel jars (1.5L + 1L + 0.4L), 3-speed + pulse, auto cut-off, 5-year warranty.",
              3499, 4999, 150, "Bajaj", "BAJ-MJX-MG1000", c, false, 4.3, 2341, "bajaj,mixer,grinder,kitchen",
              "https://images.unsplash.com/photo-1556909114-f6e7ad7d3136?w=600"),

            p("Prestige Induction Cooktop PIC 23.0",
              "2300W, 10 power levels, push-button controls, Crystal glass top, auto shut-off, 7 cooking options.",
              2799, 4199, 120, "Prestige", "PRE-IND-PIC23", c, false, 4.4, 1876, "prestige,induction,cooktop,kitchen",
              "https://images.unsplash.com/photo-1556909114-f6e7ad7d3136?w=600"),

            p("Nespresso Vertuo Next Coffee Machine",
              "Centrifusion extraction, 5 cup sizes (espresso to alto), 30-second heat-up, automatic capsule ejection, WiFi.",
              14990, 19990, 40, "Nespresso", "NES-VTRNXT-GRY", c, true, 4.7, 1234, "nespresso,coffee,machine,kitchen",
              "https://images.unsplash.com/photo-1517256673644-36ad11246d21?w=600"),

            p("Morphy Richards Pop-Up Toaster 2-Slice",
              "800W, 7 browning settings, cancel/reheat/defrost, removable crumb tray, cool-touch exterior, stainless steel.",
              2199, 3299, 200, "Morphy Richards", "MR-TSTR-2S-SS", c, false, 4.3, 1543, "morphy,toaster,kitchen,breakfast",
              "https://images.unsplash.com/photo-1504674900247-0877df9cc836?w=600"),

            p("Butterfly Rhino Pressure Cooker 5L",
              "Hard anodized aluminium, metallic finish, 2 safety valves, gasket release system, 3mm thick base.",
              1899, 2799, 200, "Butterfly", "BTF-PCK-5L-ALU", c, false, 4.2, 3456, "butterfly,pressurecooker,kitchen",
              "https://images.unsplash.com/photo-1585515320310-259814833e62?w=600"),

            p("Preethi Blue Leaf Gold Mixer Grinder 750W",
              "750W motor, 3 jars, Flexi Flow Technology, anti-fungal gasket, speed flow technology, 5-year warranty.",
              3299, 4999, 130, "Preethi", "PRT-MG-750-BLG", c, false, 4.4, 2341, "preethi,mixer,grinder,kitchen",
              "https://images.unsplash.com/photo-1556909114-f6e7ad7d3136?w=600"),

            p("Borosil Microwavable Glass Lunch Box Set (3-piece)",
              "Borosilicate glass, leak-proof lids, microwave + oven + dishwasher safe, 400ml + 320ml + 240ml.",
              1599, 2499, 300, "Borosil", "BOR-GLUNCH-3P", c, false, 4.5, 4321, "borosil,lunchbox,glass,kitchen",
              "https://images.unsplash.com/photo-1584308666744-24d5c474f2ae?w=600"),

            p("Milton Thermosteel Flip Lid Flask 500ml",
              "304 stainless steel, 24h hot + 24h cold, double wall vacuum, Thermosteel technology, spill-proof.",
              799, 1199, 500, "Milton", "MLT-FLASK-500", c, false, 4.5, 6789, "milton,flask,thermosteel,kitchen",
              "https://images.unsplash.com/photo-1416339698374-48aca6b35d58?w=600"),

            // ── Furniture & Décor ──
            p("Nilkamal Plastic Study Chair",
              "High-density polypropylene, ergonomic back support, adjustable height, 4 castor wheels, 100kg load capacity.",
              4999, 7499, 60, "Nilkamal", "NIL-STD-CHR-BLK", c, false, 4.1, 1234, "nilkamal,chair,office,study",
              "https://images.unsplash.com/photo-1555041469-a586c61ea9bc?w=600"),

            p("IKEA KALLAX Shelf Unit 4×2",
              "Particle board + melamine foil, 4×2 cube grid, 147×147cm, max 13kg per shelf, stackable, multiple inserts.",
              14999, 19999, 25, "IKEA", "IKE-KLLX-4X2-WHT", c, false, 4.5, 876, "ikea,shelf,storage,furniture",
              "https://images.unsplash.com/photo-1555041469-a586c61ea9bc?w=600"),

            p("Wooden Street Solid Sheesham Coffee Table",
              "100% solid sheesham wood, natural grain, hand-crafted, lower shelf storage, 120×60×45cm, 1-year warranty.",
              12999, 18999, 15, "Wooden Street", "WS-CFT-SSH-NAT", c, true, 4.7, 345, "woodenstreet,coffeetable,sheesham,furniture",
              "https://images.unsplash.com/photo-1555041469-a586c61ea9bc?w=600"),

            p("Pepperfry Metal & Wood Bookshelf 5-Tier",
              "Industrial design, powder-coated metal frame, solid wood shelves, 5 tiers, freestanding, 180×60×30cm.",
              8999, 13999, 20, "Pepperfry", "PPF-BSHF-5T-BLK", c, false, 4.4, 432, "pepperfry,bookshelf,industrial,furniture",
              "https://images.unsplash.com/photo-1555041469-a586c61ea9bc?w=600"),

            p("FabIndia Printed Cotton Cushion Covers (Set of 5)",
              "100% cotton, block print, 40×40cm, zipper closure, machine washable, earthy tones. Boho living room aesthetic.",
              1499, 2499, 200, "FabIndia", "FAB-CUSH-5P-PRNT", c, false, 4.4, 1543, "fabindia,cushion,homedecor,cotton",
              "https://images.unsplash.com/photo-1616486338812-3dadae4b4ace?w=600"),

            p("Godrej Interio Slimline Steel Almirah",
              "0.8mm CRCA steel, powder coat finish, 2-door, 4 shelves + hanger space, locking system, knock-down design.",
              8999, 12999, 20, "Godrej", "GDJ-ALM-SLIM-GRY", c, false, 4.3, 567, "godrej,almirah,steel,storage",
              "https://images.unsplash.com/photo-1555041469-a586c61ea9bc?w=600"),

            p("Sarita Handa Embroidered Bedsheet (King)",
              "400 TC Egyptian cotton, hand embroidered border, king size 270×275cm + 2 pillow covers, imported fabric.",
              4999, 8999, 50, "Sarita Handa", "SH-BDSH-KNG-EMB", c, true, 4.8, 234, "saritahanda,bedsheet,luxury,cotton",
              "https://images.unsplash.com/photo-1631049307264-da0ec9d70304?w=600"),

            p("Bombay Dyeing Microfibre Comforter Single",
              "350GSM microfibre fill, satin border, season-appropriate weight, single 150×230cm, machine washable.",
              1999, 3499, 150, "Bombay Dyeing", "BD-COMF-MF-SNG-BLU", c, false, 4.3, 2341, "bombaydyeing,comforter,bedding",
              "https://images.unsplash.com/photo-1631049307264-da0ec9d70304?w=600"),

            p("Story@Home Blackout Curtains (Set of 2, 5ft)",
              "100% polyester, triple weave blackout, noise reduction, thermal insulation, rod pocket, 54×60 inch per panel.",
              1899, 3499, 180, "Story@Home", "STH-CRT-BO-5FT-GRY", c, false, 4.4, 3456, "storyhome,curtains,blackout,homedecor",
              "https://images.unsplash.com/photo-1558618047-3c8c76ca7d6f?w=600"),

            p("Philips LED Slim Recessed Light 18W",
              "18W 4000K neutral white, 1600 lm, dimmable, 120mm cutout, Long-life 25,000 hours, eco-friendly.",
              999, 1799, 300, "Philips", "PHL-LED-REC-18W-NW", c, false, 4.5, 1234, "philips,led,lighting,home",
              "https://images.unsplash.com/photo-1565814329452-e1efa11c5b89?w=600"),

            p("Syska 9W Smart Wi-Fi LED Bulb",
              "9W, 900 lm, 16M colours + tunable white 2700K–6500K, Alexa + Google Home, group control, schedule, scenes.",
              799, 1299, 400, "Syska", "SYS-SMART-9W-E27", c, false, 4.2, 2341, "syska,smartbulb,alexa,wifi",
              "https://images.unsplash.com/photo-1565814329452-e1efa11c5b89?w=600"),

            // ── Cleaning & Appliances ──
            p("Dyson V15 Detect Vacuum Cleaner",
              "Laser reveals hidden dust, 230AW suction, HEPA filtration, LCD screen showing particle count, 60-min run time.",
              52900, 64900, 22, "Dyson", "DYS-V15-DET", c, true, 4.8, 765, "dyson,vacuum,cleaning,home",
              "https://images.unsplash.com/photo-1558618666-fcd25c85cd64?w=600"),

            p("iRobot Roomba j7+ Robot Vacuum",
              "PrecisionVision AI camera, avoids pet waste & cables, auto-emptying Clean Base, 2-in-1 mapping, Alexa + Google.",
              54990, 69990, 15, "iRobot", "IRT-J7PLUS", c, true, 4.7, 432, "irobot,roomba,robot,vacuum",
              "https://images.unsplash.com/photo-1558618666-fcd25c85cd64?w=600"),

            p("LG 8.5kg Front Load Washing Machine",
              "AI DD motor, TurboWash360°, steam wash, 14 programs, 1400 RPM spin, 4-star energy rating, WiFi enabled.",
              54990, 67990, 18, "LG", "LG-FHM1408BDM", c, false, 4.7, 345, "lg,washingmachine,frontload,laundry",
              "https://images.unsplash.com/photo-1582735689369-4fe89db7114c?w=600"),

            p("Whirlpool 1.5 Ton 5-Star Inverter AC",
              "5-star rated, Intellisense Inverter Technology, 3D Cool Xtended mode, HEPA+ filter, self-cleaning, R32 gas.",
              37990, 47990, 25, "Whirlpool", "WRL-AC-1.5T-5S-INV", c, false, 4.5, 234, "whirlpool,ac,inverter,airconditioner",
              "https://images.unsplash.com/photo-1609619385002-f40f1df9b7eb?w=600"),

            p("Samsung 253L Frost Free Double Door Refrigerator",
              "Frost Free, Digital Inverter Technology, 253L (185+68L), Twin Cooling Plus, MOIST FRESH zone, 2-star energy.",
              24990, 31990, 20, "Samsung", "SAM-RT28T3453UT", c, false, 4.4, 456, "samsung,refrigerator,fridge,kitchen",
              "https://images.unsplash.com/photo-1584568694244-14fbdf83bd30?w=600"),

            p("Orient Electric Ceiling Fan 1200mm",
              "1200mm blade span, 380 RPM, aerodynamic ABS blades, double ball bearing, 5-speed regulator, 75W.",
              1999, 3199, 100, "Orient", "ORN-CF-1200-WHT", c, false, 4.2, 2341, "orient,fan,ceilingfan,home",
              "https://images.unsplash.com/photo-1583847268964-b28dc8f51f92?w=600"),

            p("Prestige Clip-On Personal Fan",
              "USB powered, flexible clip, 3-speed settings, quiet operation, 360° rotation, for desk/stroller/gym.",
              799, 1499, 400, "Prestige", "PRE-CLIPFAN-USB", c, false, 4.0, 1543, "prestige,fan,personal,usb",
              "https://images.unsplash.com/photo-1583847268964-b28dc8f51f92?w=600"),

            p("Havells LED Batten 20W 4ft",
              "20W LED batten, 4000K natural white, 2000 lm, energy saving, IP20, plug-and-play, 2-year warranty.",
              699, 1099, 500, "Havells", "HAV-LED-BTN-4FT-20W", c, false, 4.4, 3456, "havells,led,batten,lighting",
              "https://images.unsplash.com/photo-1565814329452-e1efa11c5b89?w=600"),

            // ── Bath & Beauty ──
            p("Bombay Shaving Company Shaving Kit",
              "Pre-shave scrub 100ml, shaving cream 100g, aftershave balm 100ml, safety razor, 5 blades. Premium gifting.",
              1999, 2999, 100, "Bombay Shaving", "BSC-KITMALE-STD", c, false, 4.5, 1234, "bombay,shaving,grooming,mens",
              "https://images.unsplash.com/photo-1559056199-641a0ac8b55e?w=600"),

            p("Philips BT7502 Beard Trimmer",
              "7-in-1 grooming kit, Skin Protect+ system, 18 length settings, DualCut blades, 90-min battery, washable.",
              4995, 6995, 90, "Philips", "PHL-BT7502-GRN", c, true, 4.6, 2341, "philips,trimmer,beard,grooming",
              "https://images.unsplash.com/photo-1585747860715-2ba37e788b70?w=600"),

            p("Biotique Bio Papaya Face Wash 150ml",
              "Papaya enzymes, almond + manjistha, deep cleansing, controls excess oil, brightens complexion. Ayurvedic.",
              249, 399, 600, "Biotique", "BTQ-PPYA-FW-150ML", c, false, 4.3, 4321, "biotique,facewash,skincare,natural",
              "https://images.unsplash.com/photo-1556228720-195a672e8a03?w=600"),

            p("Mamaearth Vitamin C Sunscreen SPF 50",
              "PA+++ broad spectrum, SPF 50, Vitamin C, non-greasy, matte finish, 3-hour protection, all skin types, 50g.",
              399, 699, 400, "Mamaearth", "MME-VC-SPF50-50G", c, false, 4.4, 5432, "mamaearth,sunscreen,skincare,vegan",
              "https://images.unsplash.com/photo-1556228720-195a672e8a03?w=600"),

            p("Vega Professional Hair Dryer 2000W",
              "2000W motor, ionic technology, 2 heat + 2 speed settings, cool shot button, concentrator nozzle.",
              2299, 3499, 150, "Vega", "VEG-PRO-HD-2000", c, false, 4.3, 1876, "vega,hairdryer,salon,hair",
              "https://images.unsplash.com/photo-1522338242992-e1a54906a8da?w=600"),

            p("Beardo Beard Growth Oil 30ml",
              "Thyme, rosemary, jojoba, vitamin E, promotes growth, reduces patches, nourishes and conditions beard.",
              449, 699, 300, "Beardo", "BRD-GRWTH-OIL-30ML", c, false, 4.2, 2341, "beardo,beard,grooming,mens,oil",
              "https://images.unsplash.com/photo-1585747860715-2ba37e788b70?w=600"),

            // ── Art & Plants ──
            p("Ugaoo Monstera Deliciosa Live Plant",
              "Healthy live plant, 30–45cm height, classic split leaf monstera, grows up to 150cm, low-maintenance, air-purifier.",
              499, 999, 100, "Ugaoo", "UGO-MONSTERA-30CM", c, false, 4.6, 1234, "ugaoo,plant,indoor,monstera",
              "https://images.unsplash.com/photo-1463936575829-25148e1db1b8?w=600"),

            p("The Decor Mart Ceramic Vase Set (3-piece)",
              "Handcrafted ceramic, matte white + terracotta + sage, 3 different heights, minimalist style, gift-ready.",
              2499, 3999, 80, "The Decor Mart", "TDM-VASE-3P-MATTE", c, false, 4.5, 543, "decormart,vase,ceramic,homedecor",
              "https://images.unsplash.com/photo-1558618047-3c8c76ca7d6f?w=600"),

            p("Nirlon Non-Stick Cookware Set 5-Piece",
              "Hard anodized aluminium, PFOA-free non-stick, induction + gas compatible, toughened glass lids, riveted handles.",
              3999, 6999, 60, "Nirlon", "NIR-COOK-5P-NSD", c, true, 4.5, 1876, "nirlon,cookware,nonstick,kitchen",
              "https://images.unsplash.com/photo-1556909114-f6e7ad7d3136?w=600"),

            p("Wonderchef Granite 4-Piece Kadai Set",
              "Granite-coated aluminium, PFOA-free, induction base, kadai 28+24cm + fry pan + tawa, tempered glass lids.",
              4999, 7999, 50, "Wonderchef", "WC-GRAN-4P-KDI", c, false, 4.4, 1234, "wonderchef,kadai,granite,cookware",
              "https://images.unsplash.com/photo-1584308666744-24d5c474f2ae?w=600"),

            p("Solimo Premium Microfiber Towel Set (6-piece)",
              "450GSM microfiber, 2 bath + 2 hand + 2 face towels, ultra-absorbent, quick-dry, anti-bacterial, gift set.",
              1499, 2499, 200, "Solimo", "SOL-TWL-MF-6P-BLU", c, false, 4.3, 3456, "solimo,towel,microfiber,bathroom",
              "https://images.unsplash.com/photo-1631049307264-da0ec9d70304?w=600"),

            p("Pigeon by Stovekraft Polished Pressure Cooker 3L",
              "Stainless steel 304 grade, outer lid design, safety valve, 5mm base, induction + gas, 1-year warranty.",
              1699, 2799, 180, "Pigeon", "PIG-PCK-SS-3L", c, false, 4.3, 2341, "pigeon,pressurecooker,stainless,kitchen",
              "https://images.unsplash.com/photo-1585515320310-259814833e62?w=600"),

            p("Casacraft Terrazzo Side Table",
              "Terrazzo composite top, powder-coated steel legs, 40cm round, set of 2, Scandinavian design, indoor/outdoor.",
              8999, 13999, 15, "Casacraft", "CSC-SIDE-TRRZ-2P", c, true, 4.7, 123, "casacraft,sidetable,terrazzo,furniture",
              "https://images.unsplash.com/photo-1555041469-a586c61ea9bc?w=600"),

            p("Cello Kleeno EcoFresh Spin Mop with Bucket",
              "360° rotation spin mop, twin bucket system, adjustable handle 75–120cm, microfiber refill included, 5L bucket.",
              1299, 2299, 250, "Cello", "CEL-SPINMOP-ECO", c, false, 4.2, 4321, "cello,spinmop,cleaning,floor",
              "https://images.unsplash.com/photo-1558618666-fcd25c85cd64?w=600"),

            p("Asian Paints Royale Luxury Emulsion 1L",
              "Smooth finish, extreme washability, anti-bacterial, 1L covers 100 sq.ft., 1500+ shades, odour-free formula.",
              699, 999, 200, "Asian Paints", "AP-ROYALE-LUX-1L-WHT", c, false, 4.4, 765, "asianpaints,paint,wall,interior",
              "https://images.unsplash.com/photo-1558618047-3c8c76ca7d6f?w=600"),

            p("Wakefit Orthopaedic Memory Foam Mattress Queen",
              "5-zone HR foam + memory foam, medium-firm, zero motion transfer, breathable Tencel fabric cover, 10-year warranty.",
              19999, 34999, 10, "Wakefit", "WKF-MTR-MF-QN-6IN", c, true, 4.7, 2341, "wakefit,mattress,memoryfoam,sleep",
              "https://images.unsplash.com/photo-1631049307264-da0ec9d70304?w=600"),

            p("Pepperfry Velvet Sofa 3-Seater",
              "Hardwood frame, high-density foam, velvet upholstery, mid-century tapered legs, 210x85x85cm. Statement living room piece.",
              34999, 54999, 5, "Pepperfry", "PPF-SOFA-3S-VLV-BLU", c, true, 4.7, 87, "pepperfry,sofa,furniture,velvet,living",
              "https://images.unsplash.com/photo-1555041469-a586c61ea9bc?w=600"),

            p("Urban Ladder Fern Solid Wood Dining Table 6-Seater",
              "Solid mango wood, natural oil finish, 160x90cm tabletop, seats 6, hairpin metal legs, Scandinavian design.",
              29999, 44999, 6, "Urban Ladder", "UL-DT-FERN-6S-MNG", c, true, 4.8, 123, "urbanladder,dining,table,solidwood,furniture",
              "https://images.unsplash.com/photo-1555041469-a586c61ea9bc?w=600"),

            p("Ergonomic Mesh Office Chair with Lumbar Support",
              "Mesh back, adjustable lumbar, 3D armrests, seat depth adjust, synchro tilt, 120kg capacity, all-day comfort.",
              12999, 19999, 20, "Featherlite", "FTL-ERGO-MESH-BLK", c, false, 4.5, 432, "ergonomic,chair,office,lumbar,mesh",
              "https://images.unsplash.com/photo-1555041469-a586c61ea9bc?w=600"),

            p("Engineered Wood Computer Study Desk",
              "Engineered wood, walnut finish, CPU holder, keyboard tray, monitor shelf, 120x60x75cm, easy flat-pack assembly.",
              8999, 13999, 18, "Zuari", "ZUR-DESK-EW-WLN", c, false, 4.3, 345, "zuari,desk,studytable,furniture,computer",
              "https://images.unsplash.com/photo-1555041469-a586c61ea9bc?w=600"),

            p("Hindware Italian Concealed Cistern Dual Flush",
              "Concealed cistern 6/3L dual flush, corrosion-proof, easy access service panel, WELS 4-star water efficiency.",
              4999, 7999, 30, "Hindware", "HWR-CONC-CIST-DF", c, false, 4.3, 234, "hindware,bathroom,cistern,flush",
              "https://images.unsplash.com/photo-1631049307264-da0ec9d70304?w=600"),

            p("Cello Aromatica Reed Diffuser Set",
              "200ml natural reed diffuser, French lavender scent, 8 rattan reeds, lasts 60 days, home fragrance gift set.",
              699, 1199, 200, "Cello", "CEL-REED-LAV-200ML", c, false, 4.4, 876, "cello,diffuser,fragrance,homedecor",
              "https://images.unsplash.com/photo-1558618047-3c8c76ca7d6f?w=600"),

            p("IKEA RASKOG Trolley 3-Tier",
              "Steel powder-coated trolley, 3 shelves, rolling casters with brakes, 35x45x78cm, kitchen / craft storage.",
              3499, 4999, 40, "IKEA", "IKE-RASKOG-3T-GRN", c, false, 4.6, 1234, "ikea,trolley,storage,kitchen,craft",
              "https://images.unsplash.com/photo-1555041469-a586c61ea9bc?w=600")
        );
        productRepository.saveAll(products);
        log.info("Home & Living: {} products saved", products.size());
    }

    // ─────────────────────────────────────────────
    //  SPORTS & FITNESS  (52 products)
    // ─────────────────────────────────────────────
    private void seedSports(Category c) {
        List<Product> products = List.of(
            // ── Gym & Fitness ──
            p("Kore K-PVC 20 Kg Home Gym Set",
              "20kg weight plates (PVC coated) + 3ft curl bar + 5ft straight bar + dumbbell rods + clamps. Starter set.",
              2999, 4999, 80, "Kore", "KOR-HGS-20KG", c, true, 4.3, 2341, "kore,homegym,weights,fitness",
              "https://images.unsplash.com/photo-1571019614242-c5c5dee9f50b?w=600"),

            p("Lifeline Adjustable Dumbbell Set 20kg",
              "Steel hex dumbbells 2×10kg, chrome finish, rubber end caps, ergonomic knurled grip. Build at home.",
              3499, 5499, 100, "Lifeline", "LFL-ADJDB-20KG", c, false, 4.4, 1234, "lifeline,dumbbell,weights,gym",
              "https://images.unsplash.com/photo-1571019614242-c5c5dee9f50b?w=600"),

            p("PowerBlock Elite EXP Adjustable Dumbbell 50lb",
              "Adjusts from 5–50 lbs in 2.5 lb increments per side, replaces 16 pairs, compact magnetic pin selector.",
              32999, 44999, 15, "PowerBlock", "PWB-ELITE-EXP-50", c, true, 4.8, 456, "powerblock,dumbbell,adjustable,gym",
              "https://images.unsplash.com/photo-1571019614242-c5c5dee9f50b?w=600"),

            p("Decathlon Domyos Yoga Mat 8mm Premium",
              "8mm thick NBR foam, non-slip texture, alignment lines, 183×61cm, includes carry strap, eco-friendly.",
              1499, 2499, 250, "Decathlon", "DCT-YM-8MM-NBR", c, false, 4.5, 4321, "decathlon,yogamat,yoga,fitness",
              "https://images.unsplash.com/photo-1601925228005-57bbf8e6e7cb?w=600"),

            p("Manduka PRO Yoga Mat 6mm",
              "6mm dense cushion, closed-cell surface, lifetime guarantee, 71\" long, 24\" wide, superior joint protection.",
              12999, 17999, 30, "Manduka", "MAN-PRO-6MM-BLK", c, true, 4.9, 876, "manduka,yogamat,premium,yoga",
              "https://images.unsplash.com/photo-1601925228005-57bbf8e6e7cb?w=600"),

            p("Resistance Bands Set (11-piece)",
              "5 latex bands 10–50 lbs + 2 handles + 2 ankle straps + door anchor + carry bag. Full body workout.",
              999, 1999, 400, "Generic", "RES-BAND-11P", c, false, 4.3, 5432, "resistancebands,fitness,gym,workout",
              "https://images.unsplash.com/photo-1571019614242-c5c5dee9f50b?w=600"),

            p("TRX PRO3 Suspension Trainer",
              "Military-grade nylon straps, 360° rotation, all-steel carabiner, door + pole mount, beginner-to-pro guide.",
              12999, 17999, 30, "TRX", "TRX-PRO3-SUS", c, false, 4.7, 765, "trx,suspension,training,gym",
              "https://images.unsplash.com/photo-1534438327276-14e5300c3a48?w=600"),

            p("Cultfit Skipping Rope (Adjustable Cable)",
              "Ball bearing handle, 3m PVC coated cable, adjustable length, rubber grip, includes travel pouch.",
              499, 999, 600, "CultFit", "CF-SKIP-ADJ-BLK", c, false, 4.3, 3456, "cultfit,skippingrope,cardio,fitness",
              "https://images.unsplash.com/photo-1571019614242-c5c5dee9f50b?w=600"),

            p("Cosco Perfect Pushup Rotating Handles",
              "360° rotating handles, non-slip grips, ergonomic design, reduces wrist strain, max load 120kg, foam pads.",
              1299, 2499, 200, "Cosco", "CSC-PUSHUP-ROT", c, false, 4.2, 1876, "cosco,pushup,gym,workout",
              "https://images.unsplash.com/photo-1571019614242-c5c5dee9f50b?w=600"),

            p("Whey Protein Optimum Nutrition Gold Standard 2kg",
              "24g protein per scoop, whey isolate primary source, 5.5g BCAAs, 4g glutamine, 3g carbs, 30 servings.",
              4999, 6999, 100, "Optimum Nutrition", "ON-GS-WHEY-2KG-CHOC", c, true, 4.7, 3456, "optimumnutrition,whey,protein,fitness",
              "https://images.unsplash.com/photo-1593095948071-474c5cc2989d?w=600"),

            p("MuscleBlaze Whey Protein 2kg Chocolate",
              "25g protein per serving, high biological value, WADA-compliant, lab-tested, 30 servings, chocolate fudge.",
              3999, 5999, 120, "MuscleBlaze", "MB-WHEY-2KG-CHOC", c, false, 4.5, 2341, "muscleblaze,whey,protein,india",
              "https://images.unsplash.com/photo-1593095948071-474c5cc2989d?w=600"),

            p("Nivia Pro Football (Size 5)",
              "FIFA Inspected, 32-panel hand-stitched, butyl bladder, PU outer, match ball standard, all weather use.",
              1499, 2499, 200, "Nivia", "NVA-PRO-FB-S5", c, false, 4.4, 1543, "nivia,football,sports,outdoor",
              "https://images.unsplash.com/photo-1575361204480-aadea25e6e68?w=600"),

            // ── Cricket ──
            p("SG RSD Spark Cricket Bat (English Willow)",
              "Grade 3 English willow, full-size (SH), traditional shape, rounded edges, cane handle with grips, unbleached.",
              4999, 7999, 60, "SG", "SG-RSD-SPARK-EW-SH", c, true, 4.6, 876, "sg,cricket,bat,englishwillow",
              "https://images.unsplash.com/photo-1531415074968-036ba1b575da?w=600"),

            p("SS Ton Master Kashmir Willow Bat",
              "Grade A Kashmir willow, full-size, round-shaped handle, bat cover included, suitable for hardball cricket.",
              1999, 3499, 100, "SS Ton", "SS-MASTER-KW-SH", c, false, 4.2, 1234, "sston,cricket,bat,kashmirwillow",
              "https://images.unsplash.com/photo-1531415074968-036ba1b575da?w=600"),

            p("Adidas XT 2.0 Cricket Batting Gloves",
              "Sheepskin palm, PVC/polyurethane protection, cane spiral handle, leather stitching, ventilated top.",
              1299, 2199, 120, "Adidas", "ADI-XT2-BGLV-RH-L", c, false, 4.3, 876, "adidas,cricket,gloves,batting",
              "https://images.unsplash.com/photo-1531415074968-036ba1b575da?w=600"),

            p("MRF VK18 Genius Edition Cricket Bat",
              "Grade 2 English Willow, full-size, Virat Kohli signature edition, toe guard, extra grips included.",
              8999, 12999, 30, "MRF", "MRF-VK18-EW-SH", c, true, 4.8, 567, "mrf,cricket,bat,virat,englishwillow",
              "https://images.unsplash.com/photo-1531415074968-036ba1b575da?w=600"),

            p("Nike Mercurial Vapor 15 Elite FG Boots",
              "Flyknit upper, All Conditions Control (ACC) texture, Aerotrak split-sole plate, FG studs, Ronaldo preferred.",
              16995, 21995, 40, "Nike", "NK-MVC15-ELT-FG-9", c, true, 4.7, 765, "nike,football,boots,mercurial",
              "https://images.unsplash.com/photo-1511886929837-354d827aae26?w=600"),

            // ── Badminton ──
            p("Yonex Astrox 99 Pro Badminton Racket",
              "Carbon fiber + graphite frame, stiff flex, attack-oriented, 83g, recommended string tension 21–30 lbs.",
              12999, 17999, 25, "Yonex", "YNX-AX99P-WH-4U5", c, true, 4.8, 432, "yonex,badminton,racket,smash",
              "https://images.unsplash.com/photo-1574279606130-09ef8f54d7e8?w=600"),

            p("Li-Ning G-Force Superlite 3600 Racket",
              "High modulus carbon, 85g total weight, medium flex, defensive + offensive, string tension 24–28 lbs.",
              5999, 9999, 45, "Li-Ning", "LN-GF-SL3600-M-4", c, false, 4.5, 543, "lining,badminton,racket,sports",
              "https://images.unsplash.com/photo-1574279606130-09ef8f54d7e8?w=600"),

            p("Cosco Nylon Shuttlecock (Pack of 10)",
              "Premium nylon feathers, cork base, 77 speed, tournament grade, pack of 10. For indoor courts.",
              599, 999, 500, "Cosco", "CSC-SHTTL-NY-10P", c, false, 4.2, 2341, "cosco,shuttlecock,badminton,sports",
              "https://images.unsplash.com/photo-1574279606130-09ef8f54d7e8?w=600"),

            // ── Cycling ──
            p("Hero Sprint Next 26\" Mountain Bike",
              "26\" alloy wheels, 21-speed Shimano gears, front suspension fork, dual disc brakes, alloy frame, 80kg max.",
              11999, 16999, 20, "Hero", "HRO-SPRNT-26-21S", c, false, 4.2, 765, "hero,mtb,mountainbike,cycling",
              "https://images.unsplash.com/photo-1558981285-6f0c94958bb6?w=600"),

            p("Btwin 700C Road Bike",
              "27.5\" lightweight alloy frame, 21-speed Shimano gears, V-brakes, double-wall alloy wheels, city/trail.",
              14999, 19999, 15, "Btwin", "BTW-700C-RDB-21S", c, false, 4.3, 432, "btwin,roadbike,cycling,sports",
              "https://images.unsplash.com/photo-1558981285-6f0c94958bb6?w=600"),

            p("Helmet Aero + Cycling Helmet",
              "EPS foam liner, adjustable retention system, 22 vents, reflective strips, CE EN 1078 certified, 250g.",
              1999, 3499, 80, "Btwin", "BTW-HLMT-AERO-BLK-M", c, false, 4.4, 543, "btwin,helmet,cycling,safety",
              "https://images.unsplash.com/photo-1558981285-6f0c94958bb6?w=600"),

            // ── Running ──
            p("Garmin Forerunner 965 GPS Running Watch",
              "1.4\" AMOLED, titanium bezel, built-in maps, Recovery Time Advisor, Training Readiness, 31h GPS battery.",
              74990, 84990, 12, "Garmin", "GRM-FR965-WHT", c, true, 4.9, 234, "garmin,running,watch,gps",
              "https://images.unsplash.com/photo-1523275335684-37898b6baf30?w=600"),

            p("ASICS Gel-Nimbus 26 Running Shoes",
              "GEL technology heel + forefoot, FF BLAST PLUS ECO midsole, LITETRUSS medial support, 10mm drop.",
              14999, 19999, 60, "ASICS", "ASC-GN26-BLU-9", c, true, 4.7, 876, "asics,running,shoes,gel",
              "https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=600"),

            p("Brooks Ghost 16 Running Shoes",
              "DNA LOFT v3 midsole, segmented crash pad, 3D Stretch Print, heel and notch, ideal neutral runner.",
              14995, 19995, 50, "Brooks", "BRK-GHOST16-NVY-9", c, false, 4.7, 543, "brooks,running,shoes,neutral",
              "https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=600"),

            p("2XU Compression Run Shorts",
              "80% nylon 20% elastane, PWX flex compression, flatlock seams, 2 side pockets, 7\" inseam, UV50+.",
              3499, 4999, 100, "2XU", "2XU-CRS-BLK-M", c, false, 4.5, 432, "2xu,compression,running,sports",
              "https://images.unsplash.com/photo-1506629082955-511b1aa562c8?w=600"),

            p("Saucony Endorphin Speed 4",
              "SPEEDROLL tech, PWRRUN PB foam, S/PRINT nylon plate, 8mm drop, optimal for tempo & race day runs.",
              16999, 22999, 30, "Saucony", "SAU-ES4-WHT-9", c, false, 4.7, 345, "saucony,running,racing,shoes",
              "https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=600"),

            // ── Swimming & Outdoor ──
            p("Speedo Fastskin Pure Intent Goggles",
              "Hydrodynamic design, mirrored lens, UV protection, easy-adjust strap, IQ fit technology, competition grade.",
              2999, 4499, 60, "Speedo", "SPD-FSKIN-PI-BLK", c, false, 4.6, 543, "speedo,goggles,swimming,competition",
              "https://images.unsplash.com/photo-1560090995-01632a28895b?w=600"),

            p("Head Aqua Swim Cap (Silicone)",
              "100% silicone, unisex, wrinkle-free, no-hair-pull, one size fits most, chlorine-resistant, long lasting.",
              699, 1199, 300, "Head", "HEAD-SWIM-CAP-SIL-BLU", c, false, 4.4, 765, "head,swimmingcap,silicone,swim",
              "https://images.unsplash.com/photo-1560090995-01632a28895b?w=600"),

            p("Quechua Arpenaz 30L Hiking Backpack",
              "30L, rain cover included, hipbelt + sternum strap, hydration system compatible, back-ventilation, 900g.",
              2999, 4999, 80, "Quechua", "QUE-ARPH-30L-BLK", c, false, 4.5, 876, "quechua,hiking,backpack,outdoor",
              "https://images.unsplash.com/photo-1553062407-98eeb64c6a62?w=600"),

            p("Decathlon Forclaz 100 Compact Tent 2-Person",
              "20D nylon, 2-person, 1.5kg, easy-set 2-pole design, full floor, waterproof 1500mm HH, all-season.",
              4999, 7999, 30, "Forclaz", "FRC-TENT-100-2P", c, false, 4.4, 432, "forclaz,tent,camping,outdoor",
              "https://images.unsplash.com/photo-1504280390367-361c6d9f38f4?w=600"),

            p("Coleman Classic 12-Can Cooler",
              "12-can capacity, keeps cold 3x longer, antimicrobial liner, leak-resistant, EZ-Clean liner, carrying handle.",
              2999, 4499, 60, "Coleman", "COL-12CAN-COOL-BLU", c, false, 4.4, 345, "coleman,cooler,camping,outdoor",
              "https://images.unsplash.com/photo-1504280390367-361c6d9f38f4?w=600"),

            // ── Tennis & Squash ──
            p("Wilson Clash 100 V2 Tennis Racket",
              "Carbon mapping, FreeFlex tech, 100 sq.in. head, 290g weight, 10.0mm beam, stable + flexible, unstrung.",
              14999, 19999, 20, "Wilson", "WLS-CLASH100V2-4G", c, false, 4.7, 234, "wilson,tennis,racket,sports",
              "https://images.unsplash.com/photo-1554068865-24cecd4e34b8?w=600"),

            p("Head Graphene 360+ Radical MP Tennis Racket",
              "Graphene 360+, 98 sq.in., 295g, 21.3mm beam, medium-high players, bundled with 3 balls + racket bag.",
              13999, 18999, 15, "Head", "HEAD-RAD-MP-360", c, false, 4.6, 176, "head,tennis,racket,sports",
              "https://images.unsplash.com/photo-1554068865-24cecd4e34b8?w=600"),

            p("Dunlop Blackstorm Titanium Squash Racket",
              "Titanium + graphite, 135g, 500cm² head, mid-plus beam, power oriented. Ideal intermediate/advanced.",
              6999, 9999, 25, "Dunlop", "DUN-BSTM-TI-G135", c, false, 4.5, 123, "dunlop,squash,racket,sports",
              "https://images.unsplash.com/photo-1554068865-24cecd4e34b8?w=600"),

            // ── Water Sports ──
            p("Voit Wave 9.5 SUP Stand-Up Paddleboard",
              "9.5\" inflatable iSUP, 15cm thick, 130kg capacity, triple rail, adjustable paddle + leash + pump + bag.",
              24999, 34999, 8, "Voit", "VOIT-SUP-95-BLU", c, false, 4.5, 87, "voit,sup,paddleboard,watersports",
              "https://images.unsplash.com/photo-1560090995-01632a28895b?w=600"),

            // ── Fitness Clothing ──
            p("Nike Dri-FIT Training T-Shirt",
              "100% recycled polyester, Dri-FIT technology, relaxed fit, graphics on chest, odour-resistant treatment.",
              1995, 2995, 300, "Nike", "NK-DRFT-TEE-BLK-L", c, false, 4.4, 3456, "nike,tshirt,dryfit,mens",
              "https://images.unsplash.com/photo-1576566588028-4147f3842f27?w=600"),

            p("Under Armour HeatGear Compression Shirt",
              "UA HeatGear fabric, 4-way stretch, anti-odour technology, flatlock seams, form-fitting, UPF 30+.",
              2499, 3499, 200, "Under Armour", "UA-HGR-COMP-BLK-M", c, false, 4.5, 2341, "underarmour,compression,training,sports",
              "https://images.unsplash.com/photo-1576566588028-4147f3842f27?w=600"),

            p("Adidas Tiro 23 Training Pants",
              "100% polyester, elastic waistband + drawcord, tapered fit, reflective elements, zippered pockets.",
              2499, 3999, 200, "Adidas", "ADI-TIRO23-BLK-M", c, false, 4.3, 1876, "adidas,pants,training,sports",
              "https://images.unsplash.com/photo-1506629082955-511b1aa562c8?w=600"),

            p("Reebok Classic Workout Plus Shoes",
              "Full-grain leather upper, compression-moulded EVA midsole, pivot point outsole, classic fitness icon.",
              6999, 9999, 80, "Reebok", "RBK-WKT-PLUS-WHT-9", c, false, 4.4, 1234, "reebok,shoes,fitness,classic",
              "https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=600"),

            p("Spalding NBA Official Game Basketball Size 7",
              "Official NBA game ball, full-grain Horween leather, 29.5\" circumference, butyl bladder, wide channel design.",
              12999, 17999, 40, "Spalding", "SPA-NBA-OGB-S7", c, true, 4.8, 345, "spalding,basketball,nba,sports",
              "https://images.unsplash.com/photo-1575361204480-aadea25e6e68?w=600"),

            p("Cosco Smash Volleyball Size 4",
              "PVC laminated, size 4, 18-panel, machine stitched, nylon wound, approved for school & club use.",
              899, 1499, 150, "Cosco", "CSC-SMSH-VB-S4", c, false, 4.1, 876, "cosco,volleyball,sports,outdoor",
              "https://images.unsplash.com/photo-1575361204480-aadea25e6e68?w=600"),

            p("Nivia Storm Basketball Size 7",
              "PU composite cover, cushioned channel, nylon wound butyl bladder, official size+weight, outdoor + indoor.",
              1299, 2199, 100, "Nivia", "NVA-STR-BB-S7", c, false, 4.2, 543, "nivia,basketball,sports,outdoor",
              "https://images.unsplash.com/photo-1575361204480-aadea25e6e68?w=600"),

            p("Vector X Force-5 Hockey Stick",
              "Fiberglass composite, J-hook shape, 36.5 inch mid-bow, 9m carbon, suitable for astro & field hockey.",
              2499, 3999, 40, "Vector X", "VX-FORCE5-HS-36.5", c, false, 4.3, 234, "vectorx,hockey,stick,sports",
              "https://images.unsplash.com/photo-1531415074968-036ba1b575da?w=600"),

            p("Reebok CrossFit Nano X3 Training Shoes",
              "Floatride Energy Foam, Flexweave upper, wide toe box, low-profile heel, optimal for WODs, deadlifts, rope climbs.",
              9999, 13999, 60, "Reebok", "RBK-NANO-X3-BLK-9", c, false, 4.6, 765, "reebok,crossfit,training,shoes",
              "https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=600"),

            p("Probott Insulated Sports Water Bottle 750ml",
              "304 stainless steel, double-wall vacuum, 24h cold / 12h hot, BPA free, wide mouth, leak-proof sports cap.",
              899, 1499, 400, "Probott", "PBT-SPT-750-BLK", c, false, 4.5, 3456, "probott,waterbottle,sports,stainless",
              "https://images.unsplash.com/photo-1416339698374-48aca6b35d58?w=600"),

            p("Decathlon Artengo 190 Tennis Ball (Pack of 4)",
              "ITF approved, extra-duty felt, pressurised, consistent bounce, suitable for clay & hard courts, pack of 4.",
              399, 699, 600, "Artengo", "ART-190-TB-4P", c, false, 4.4, 1543, "artengo,tennis,ball,sports",
              "https://images.unsplash.com/photo-1554068865-24cecd4e34b8?w=600"),

            p("Nivia Caribbean Football Gloves (Goalkeeper)",
              "2mm foam latex palm, 4mm backhand padding, adjustable wrist strap, finger spines, size 8/9/10.",
              1299, 2199, 60, "Nivia", "NVA-GK-GLV-CAR-9", c, false, 4.2, 345, "nivia,goalkeeper,gloves,football",
              "https://images.unsplash.com/photo-1511886929837-354d827aae26?w=600"),

            p("Adidas Ace Shin Guards",
              "Anatomically shaped EVA, integrated ankle guards, moisture-wicking inner sleeve, sizes XS–XL.",
              999, 1799, 150, "Adidas", "ADI-ACE-SG-BLK-M", c, false, 4.3, 543, "adidas,shinguards,football,protection",
              "https://images.unsplash.com/photo-1511886929837-354d827aae26?w=600"),

            p("Aurion Table Tennis Table (Rollaway)",
              "19mm thick MDF top, 76cm high, 5mm playing surface, 9 x 5 ft, foldable + rollaway, includes net+bats.",
              24999, 34999, 8, "Aurion", "AUR-TT-ROLL-STD", c, false, 4.5, 123, "aurion,tabletennis,tt,sports",
              "https://images.unsplash.com/photo-1571019614242-c5c5dee9f50b?w=600")
        );
        productRepository.saveAll(products);
        log.info("Sports & Fitness: {} products saved", products.size());
    }

    // ─────────────────────────────────────────────
    //  BOOKS & STATIONERY  (52 products)
    // ─────────────────────────────────────────────
    private void seedBooks(Category c) {
        List<Product> products = List.of(
            p("Atomic Habits — James Clear",
              "An Easy & Proven Way to Build Good Habits & Break Bad Ones. #1 NYT bestseller. Over 20M copies sold globally.",
              399, 599, 500, "Penguin", "BK-ATMHBT-EN", c, true, 4.9, 25432, "book,habits,selfhelp,jamesclear",
              "https://images.unsplash.com/photo-1535398089889-dd807df1dfaa?w=600"),

            p("The Psychology of Money — Morgan Housel",
              "Timeless lessons on wealth, greed, and happiness. Explores the emotional side of financial decision-making.",
              349, 549, 450, "Jaico", "BK-PSYCH-MONEY-EN", c, true, 4.8, 18765, "book,money,finance,psychology",
              "https://images.unsplash.com/photo-1535398089889-dd807df1dfaa?w=600"),

            p("Rich Dad Poor Dad — Robert Kiyosaki",
              "What the rich teach their kids about money. Challenges conventional thinking about work and financial independence.",
              299, 499, 600, "Manjul", "BK-RDAD-EN", c, true, 4.7, 32145, "book,finance,money,robertkiyosaki",
              "https://images.unsplash.com/photo-1535398089889-dd807df1dfaa?w=600"),

            p("The Alchemist — Paulo Coelho",
              "A magical story about following your dreams. The most translated book in history by a living author. 65M+ copies.",
              299, 399, 400, "HarperCollins", "BK-ALCHEM-EN", c, false, 4.7, 21456, "book,fiction,paulocoelho,spiritual",
              "https://images.unsplash.com/photo-1512814574534-63b4f07a3cdb?w=600"),

            p("Ikigai: The Japanese Secret to a Long Life — Héctor García",
              "The Japanese concept of finding your purpose. Lessons from Okinawa's centenarians on living a full life.",
              299, 499, 350, "Penguin", "BK-IKIGAI-EN", c, true, 4.6, 12345, "book,ikigai,japanese,purpose",
              "https://images.unsplash.com/photo-1512814574534-63b4f07a3cdb?w=600"),

            p("Zero to One — Peter Thiel",
              "Notes on startups, or how to build the future. Peter Thiel's definitive guide to entrepreneurship and innovation.",
              349, 499, 200, "Virgin Books", "BK-ZERTOONE-EN", c, false, 4.7, 8765, "book,startup,business,entrepreneurship",
              "https://images.unsplash.com/photo-1535398089889-dd807df1dfaa?w=600"),

            p("Sapiens: A Brief History of Humankind — Yuval Noah Harari",
              "How Homo sapiens came to dominate Earth. A sweeping narrative of human history from the Stone Age to Silicon Valley.",
              449, 699, 300, "Vintage", "BK-SAPIENS-EN", c, true, 4.8, 15678, "book,history,science,harari",
              "https://images.unsplash.com/photo-1512814574534-63b4f07a3cdb?w=600"),

            p("Think and Grow Rich — Napoleon Hill",
              "Classic personal development masterpiece. 13 proven principles distilled from 500 successful people's stories.",
              249, 399, 500, "Fingerprint", "BK-THKGRW-EN", c, false, 4.6, 19876, "book,selfhelp,motivation,classic",
              "https://images.unsplash.com/photo-1535398089889-dd807df1dfaa?w=600"),

            p("The 5AM Club — Robin Sharma",
              "Own your morning, elevate your life. 4-step ritual: 20 min exercise + 20 min reflection + 20 min learning.",
              349, 499, 350, "Harper", "BK-5AMCLUB-EN", c, false, 4.4, 11234, "book,morning,productivity,robinsharma",
              "https://images.unsplash.com/photo-1512814574534-63b4f07a3cdb?w=600"),

            p("Shoe Dog — Phil Knight",
              "A memoir by the creator of Nike. Raw, honest account of the early years of building one of the world's most iconic brands.",
              399, 599, 200, "Simon & Schuster", "BK-SHOEDOG-EN", c, false, 4.8, 9876, "book,memoir,nike,philknight,business",
              "https://images.unsplash.com/photo-1535398089889-dd807df1dfaa?w=600"),

            p("The Lean Startup — Eric Ries",
              "How today's entrepreneurs use continuous innovation to create radically successful businesses. Must-read for founders.",
              399, 599, 150, "Crown Business", "BK-LEANSTRT-EN", c, false, 4.7, 7654, "book,startup,lean,business,entrepreneurship",
              "https://images.unsplash.com/photo-1535398089889-dd807df1dfaa?w=600"),

            p("Deep Work — Cal Newport",
              "Rules for focused success in a distracted world. Professional activities in a distraction-free environment.",
              349, 499, 300, "Grand Central", "BK-DEEPWRK-EN", c, true, 4.7, 13456, "book,productivity,focus,calnewport",
              "https://images.unsplash.com/photo-1512814574534-63b4f07a3cdb?w=600"),

            p("Can't Hurt Me — David Goggins",
              "Master your mind and defy the odds. David Goggins' journey from 300-pound exterminator to Navy SEAL.",
              399, 599, 250, "Lioncrest", "BK-CNTHURTME-EN", c, false, 4.8, 16789, "book,mindset,motivation,davigoggins",
              "https://images.unsplash.com/photo-1535398089889-dd807df1dfaa?w=600"),

            p("The 7 Habits of Highly Effective People — Covey",
              "Powerful lessons in personal change. The bedrock of leadership and management training worldwide. 40M+ sold.",
              349, 499, 300, "Simon & Schuster", "BK-7HABITS-EN", c, false, 4.7, 22345, "book,habits,leadership,covey",
              "https://images.unsplash.com/photo-1535398089889-dd807df1dfaa?w=600"),

            p("Harry Potter and the Philosopher's Stone (Illustrated)",
              "Illustrated collector's edition with stunning artwork by Jim Kay. Hardcover, 256 pages, full colour throughout.",
              2499, 3499, 150, "Bloomsbury", "BK-HP1-ILLUS-HC", c, true, 4.9, 34567, "book,harrypotter,fiction,jkrowling",
              "https://images.unsplash.com/photo-1512814574534-63b4f07a3cdb?w=600"),

            p("Harry Potter Complete 8-Book Box Set",
              "All 7 novels + Harry Potter and the Cursed Child. Paperback boxset with exclusive cover art. Ideal gift.",
              3999, 5999, 100, "Bloomsbury", "BK-HP-BOXSET-8P", c, true, 4.9, 12345, "book,harrypotter,fiction,boxset",
              "https://images.unsplash.com/photo-1512814574534-63b4f07a3cdb?w=600"),

            p("The Midnight Library — Matt Haig",
              "Nora Seed discovers a library between life and death containing books of all the lives she could have lived.",
              349, 499, 200, "Canongate", "BK-MIDLIB-EN", c, false, 4.6, 9876, "book,fiction,matthaig,philosophical",
              "https://images.unsplash.com/photo-1512814574534-63b4f07a3cdb?w=600"),

            p("It Ends With Us — Colleen Hoover",
              "A courageous story about love, choices and breaking the cycle. #1 TikTok BookTok phenomenon worldwide.",
              349, 499, 400, "Atria Books", "BK-IEWU-EN", c, false, 4.5, 31456, "book,fiction,romance,colleenhoover",
              "https://images.unsplash.com/photo-1512814574534-63b4f07a3cdb?w=600"),

            p("Fourth Wing — Rebecca Yarros",
              "Dragon riders, romance and war. Violet Sorrengail enters Basgiath War College. Fantasy romance phenomenon.",
              499, 699, 300, "Orbit Books", "BK-FTHWNG-EN", c, true, 4.6, 23456, "book,fantasy,romance,dragons,fiction",
              "https://images.unsplash.com/photo-1512814574534-63b4f07a3cdb?w=600"),

            p("Educated — Tara Westover",
              "A memoir about a girl who grows up in rural Idaho, survives an abusive family, and earns a Cambridge PhD.",
              349, 549, 200, "Windmill Books", "BK-EDUCATED-EN", c, false, 4.8, 14567, "book,memoir,education,tarawestover",
              "https://images.unsplash.com/photo-1535398089889-dd807df1dfaa?w=600"),

            p("The Power of Now — Eckhart Tolle",
              "A guide to spiritual enlightenment. The importance of living in the present moment. 10M+ copies sold.",
              299, 449, 300, "Yogi Impressions", "BK-PWNOW-EN", c, false, 4.6, 16789, "book,spiritual,mindfulness,eckharttolle",
              "https://images.unsplash.com/photo-1535398089889-dd807df1dfaa?w=600"),

            p("Surrounded by Idiots — Thomas Erikson",
              "Understand 4 human behaviour types and why some people just don't listen. Bestseller in 40+ languages.",
              349, 549, 250, "Ebury Press", "BK-SRNDIDIOTS-EN", c, false, 4.4, 12345, "book,psychology,communication,behaviour",
              "https://images.unsplash.com/photo-1535398089889-dd807df1dfaa?w=600"),

            // ── Indian Authors ──
            p("Wings of Fire — Dr. APJ Abdul Kalam",
              "The autobiography of one of India's greatest scientists and former President. Inspiring story of determination.",
              199, 299, 600, "Universities Press", "BK-WNGFIRE-EN", c, true, 4.9, 45678, "book,kalam,india,autobiography,inspirational",
              "https://images.unsplash.com/photo-1535398089889-dd807df1dfaa?w=600"),

            p("The Guide — R.K. Narayan",
              "Set in fictional Malgudi, Raju the ex-convict becomes a spiritual guide. India's most celebrated novel. Sahitya Akademi Award.",
              199, 349, 300, "Penguin Modern Classics", "BK-GUIDE-RKN-EN", c, false, 4.7, 8765, "book,rknarayan,malgudi,indian,classic",
              "https://images.unsplash.com/photo-1512814574534-63b4f07a3cdb?w=600"),

            p("The God of Small Things — Arundhati Roy",
              "Booker Prize winner. Story of forbidden love in Kerala in the backdrop of the caste system and social hypocrisy.",
              299, 499, 200, "Fourth Estate", "BK-GODSMLL-EN", c, false, 4.7, 12345, "book,arundhatiroy,india,bookerprize,fiction",
              "https://images.unsplash.com/photo-1512814574534-63b4f07a3cdb?w=600"),

            p("Five Point Someone — Chetan Bhagat",
              "What not to do at IIT. Three friends navigate engineering college, friendship, and love. Started the Indian campus novel trend.",
              150, 250, 500, "Rupa Publications", "BK-5PTSMONE-CB-EN", c, false, 4.2, 23456, "book,chetanbhagat,iit,india,campus",
              "https://images.unsplash.com/photo-1535398089889-dd807df1dfaa?w=600"),

            p("The Rozabal Line — Ashwin Sanghi",
              "Da Vinci Code meets Indian history. A thriller spanning centuries linking Jesus Christ to Kashmir. Ashwin Sanghi debut.",
              299, 499, 200, "Westland", "BK-ROZABL-AS-EN", c, false, 4.3, 5432, "book,thriller,india,ashwinsanghi,history",
              "https://images.unsplash.com/photo-1512814574534-63b4f07a3cdb?w=600"),

            p("Chanakya's Chant — Ashwin Sanghi",
              "Two parallel narratives — Chanakya's ancient India and modern political India. A gripping political thriller.",
              299, 499, 200, "Westland", "BK-CKYCH-AS-EN", c, false, 4.5, 8765, "book,chanakya,thriller,india,history",
              "https://images.unsplash.com/photo-1512814574534-63b4f07a3cdb?w=600"),

            // ── Academic & Competitive ──
            p("Objective NCERT at Your Fingertips — Physics Class 11 & 12",
              "Chapter-wise NCERT MCQs, topic-wise categorisation, assertion-reason, NEET/JEE last 10 years questions.",
              599, 899, 400, "MTG", "BK-ONCRTPHY-MTG", c, false, 4.4, 12345, "book,ncert,physics,neet,jee,competitive",
              "https://images.unsplash.com/photo-1513475382585-d06e58bcb0e0?w=600"),

            p("Arihant 40 Days NEET Chemistry",
              "40 day rapid revision plan, chapter-wise theory + practice questions, mock tests, previous year analysis.",
              499, 799, 500, "Arihant", "BK-40DNEET-CHM-ARH", c, false, 4.3, 8765, "book,neet,chemistry,arihant,medical",
              "https://images.unsplash.com/photo-1513475382585-d06e58bcb0e0?w=600"),

            p("Quantitative Aptitude — R.S. Aggarwal",
              "Comprehensive guide for competitive exams. 250+ types of questions, chapter-wise solved examples, tips & tricks.",
              549, 849, 600, "S. Chand", "BK-QAPT-RSA", c, false, 4.5, 23456, "book,aptitude,rsaggarwal,cat,competitive",
              "https://images.unsplash.com/photo-1513475382585-d06e58bcb0e0?w=600"),

            p("Verbal & Non-Verbal Reasoning — R.S. Aggarwal",
              "Over 100 types of reasoning questions for SSC, banking, Railways. Fully solved examples, tips, practice sets.",
              449, 699, 500, "S. Chand", "BK-VNV-RSA", c, false, 4.4, 19876, "book,reasoning,rsaggarwal,ssc,banking",
              "https://images.unsplash.com/photo-1513475382585-d06e58bcb0e0?w=600"),

            p("Indian Polity — M. Laxmikanth 7th Edition",
              "Gold standard for UPSC Civil Services. Constitutional framework, governance, political parties, elections.",
              699, 999, 400, "Tata McGraw Hill", "BK-INDPOL-LAXMI-7E", c, false, 4.8, 34567, "book,upsc,polity,laxmikanth,ias",
              "https://images.unsplash.com/photo-1513475382585-d06e58bcb0e0?w=600"),

            p("IAS Made Easy Geography — Majid Husain",
              "Physical, economic and human geography. Comprehensive UPSC preparation with maps, diagrams, MCQs.",
              699, 1099, 300, "McGraw Hill", "BK-GEOGR-MAJID-IAS", c, false, 4.6, 8765, "book,upsc,geography,majid,ias",
              "https://images.unsplash.com/photo-1513475382585-d06e58bcb0e0?w=600"),

            p("Clean Code — Robert C. Martin",
              "A handbook of agile software craftsmanship. Best practices for writing maintainable, readable code. Must-have for devs.",
              599, 899, 200, "Pearson", "BK-CLNCODE-RCM", c, true, 4.8, 12345, "book,programming,cleancode,software,dev",
              "https://images.unsplash.com/photo-1513475382585-d06e58bcb0e0?w=600"),

            p("Designing Data-Intensive Applications — Martin Kleppmann",
              "Deep dive into distributed systems, databases and data streaming. The O'Reilly bible for backend engineers.",
              1299, 1999, 100, "O'Reilly", "BK-DDIA-MK", c, true, 4.9, 6789, "book,system,design,backend,programming",
              "https://images.unsplash.com/photo-1513475382585-d06e58bcb0e0?w=600"),

            p("Cracking the Coding Interview — Gayle McDowell",
              "189 programming interview questions and solutions. Prep for Google, Amazon, Microsoft, Facebook interviews.",
              799, 1299, 300, "CareerCup", "BK-CTCI-6E", c, true, 4.8, 23456, "book,interview,coding,dsa,programming",
              "https://images.unsplash.com/photo-1513475382585-d06e58bcb0e0?w=600"),

            p("System Design Interview Vol. 1 — Alex Xu",
              "Step-by-step guide to design TinyURL, YouTube, WhatsApp, Uber and 15 other systems. FAANG interview prep.",
              799, 1299, 250, "ByteByteGo", "BK-SDI-V1-AX", c, true, 4.8, 18765, "book,systemdesign,interview,dev,faang",
              "https://images.unsplash.com/photo-1513475382585-d06e58bcb0e0?w=600"),

            p("The Pragmatic Programmer — Hunt & Thomas",
              "Your journey to mastery. 20th anniversary edition with new sections on agile, functional programming, concurrency.",
              1099, 1599, 150, "Addison-Wesley", "BK-PRAGPROG-20AE", c, false, 4.9, 9876, "book,programming,dev,pragmatic,software",
              "https://images.unsplash.com/photo-1513475382585-d06e58bcb0e0?w=600"),

            // ── Stationery ──
            p("Pilot G2 Gel Pen (Pack of 12, Blue)",
              "0.7mm tip, retractable, smooth-writing gel ink, refillable, ergonomic grip, cap-and-clip design, 12-pack.",
              599, 899, 400, "Pilot", "PLT-G2-12P-BLU-0.7", c, false, 4.7, 8765, "pilot,pen,gel,stationery,office",
              "https://images.unsplash.com/photo-1456735190827-d1262f71b8a3?w=600"),

            p("Staedtler Triplus Fineliner Set (20 colours)",
              "0.3mm tip, dry-safe up to 3 weeks, ergonomic triangular grip, washable ink, 20 vibrant colours.",
              899, 1299, 300, "Staedtler", "STDT-TPFL-20C", c, false, 4.8, 5432, "staedtler,fineliner,stationery,art,drawing",
              "https://images.unsplash.com/photo-1456735190827-d1262f71b8a3?w=600"),

            p("Rhodia A5 Dot Grid Notebook",
              "90g ivory Clairefontaine paper, dot grid, 80 pages, stiff cover, ribbon bookmark, elastic closure. French quality.",
              899, 1299, 200, "Rhodia", "RHD-A5-DOT-BLK", c, false, 4.8, 2341, "rhodia,notebook,dotgrid,stationery",
              "https://images.unsplash.com/photo-1587614382346-4ec70e388b28?w=600"),

            p("Moleskine Classic Ruled Notebook Large",
              "Legendary black soft cover, 240 pages, inner pocket, bookmark ribbon, elastic closure. The writer's companion.",
              1199, 1699, 250, "Moleskine", "MLK-CLS-RULE-LRG-BLK", c, true, 4.7, 6789, "moleskine,notebook,ruled,stationery,writing",
              "https://images.unsplash.com/photo-1587614382346-4ec70e388b28?w=600"),

            p("Faber-Castell Mechanical Pencil 0.5mm (3-piece)",
              "0.5mm lead, twist retractable tip, rubberised grip zone, HB lead included, refillable, ergonomic design.",
              449, 699, 350, "Faber-Castell", "FC-MECH-0.5-3P", c, false, 4.6, 3456, "fabercastell,pencil,mechanical,stationery",
              "https://images.unsplash.com/photo-1456735190827-d1262f71b8a3?w=600"),

            p("Sakura Micron Pigma Pen Set (8-piece)",
              "0.05–0.8mm sizes, archival quality, waterproof, fade-proof, for illustration, comics, technical drawing.",
              1299, 1899, 150, "Sakura", "SAK-MICRON-8P-BLK", c, false, 4.8, 2341, "sakura,pigma,pen,art,illustration",
              "https://images.unsplash.com/photo-1456735190827-d1262f71b8a3?w=600"),

            p("Cello Butterflow Ball Pen Box (50 Pens, Blue)",
              "Smooth buttery tip, consistent ink flow, smear-free, 0.7mm tip, 50-pen value box for school/office.",
              299, 499, 1000, "Cello", "CEL-BTRF-50P-BLU", c, false, 4.2, 12345, "cello,ballpen,stationery,school,office",
              "https://images.unsplash.com/photo-1456735190827-d1262f71b8a3?w=600"),

            p("Doms Scale Drawing Kit (Set of 15)",
              "Geometry set including rulers, compass, protractor, set squares, divider, eraser, pencil — for students.",
              249, 399, 800, "Doms", "DOMS-DRWKT-15P", c, false, 4.3, 8765, "doms,geometry,drawing,stationery,student",
              "https://images.unsplash.com/photo-1456735190827-d1262f71b8a3?w=600"),

            p("Kokuyo Campus Notebook A4 (Pack of 5)",
              "B-ruled lines, 70 GSM paper, 100 pages each, spiral-bound, tear-resistant micro-perforated pages.",
              799, 1199, 400, "Kokuyo", "KOK-CAMP-A4-5P", c, false, 4.5, 4321, "kokuyo,campus,notebook,stationery,japan",
              "https://images.unsplash.com/photo-1587614382346-4ec70e388b28?w=600"),

            p("Post-it Super Sticky Notes Assorted (6-pack)",
              "Super-sticky adhesive, 90 sheets/pad, 6 assorted colours, 76×76mm, sticks to low-adhesion surfaces.",
              699, 999, 500, "3M Post-it", "3M-POSTIT-SS-6P", c, false, 4.6, 6789, "postit,notes,stationery,office,productivity",
              "https://images.unsplash.com/photo-1587614382346-4ec70e388b28?w=600"),

            p("Faber-Castell Polychromos 72 Colour Pencils",
              "Oil-based colour pencils, lightfast, break-resistant 3.8mm core, tin box, used by professional artists.",
              5999, 8499, 60, "Faber-Castell", "FC-POLY-72-TIN", c, true, 4.9, 3456, "fabercastell,coloured,pencils,art,professional",
              "https://images.unsplash.com/photo-1456735190827-d1262f71b8a3?w=600"),

            p("Wacom Intuos S Wireless Graphics Tablet",
              "7.9×6.3\" drawing area, 4096 pen pressure, BT wireless, 4 customisable keys, bundled Corel Painter Essentials.",
              7990, 10990, 40, "Wacom", "WAC-INTUOS-S-BT-BLK", c, true, 4.7, 2341, "wacom,tablet,digital,art,drawing",
              "https://images.unsplash.com/photo-1587614382346-4ec70e388b28?w=600"),

            p("Artline 210 Fineliner Pen (Pack of 12)",
              "0.6mm tip, metal-clad tip, acid-free and archival quality, vivid colours, waterproof, 12-pen pack.",
              699, 999, 300, "Artline", "ART-210-12P-MIX", c, false, 4.5, 1876, "artline,fineliner,art,stationery,drawing",
              "https://images.unsplash.com/photo-1456735190827-d1262f71b8a3?w=600")
        );
        productRepository.saveAll(products);
        log.info("Books & Stationery: {} products saved", products.size());
    }
}
