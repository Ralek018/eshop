INSERT INTO products (product_id, category_id, manufacturer, name, price, stock_quantity, created_at,
                      description, specifications, image_url)

SELECT nextval('product_seq'),
       (SELECT c.category_id FROM categories c WHERE c.spec_type = v.spec_type),
       v.manufacturer,
       v.name,
       v.price,
       v.stock,
       now() - v.hours_ago * interval '1 hour',
       v.description,
       v.specs::jsonb,
       'http://localhost:8080/images/product-placeholder.svg'
FROM (VALUES
          -- Graphics cards: 25 products -> 3 pages at size=12 (12 + 12 + 1)
          ('GPU', 'MSI', 'GeForce RTX 4060 Ventus 2X Black 8G OC', 299.99, 18, 12, 'Compact dual-fan card for smooth 1080p gaming.',
           '{"gpu": "GeForce RTX 4060", "memorySize": 8, "memoryType": "GDDR6", "cooler": "Dual fan", "cudaCores": 3072, "wattage": 115}'),
          ('GPU', 'ASUS', 'Dual GeForce RTX 4060 OC 8GB', 319.99, 4, 18, 'Factory-overclocked RTX 4060 with a quiet dual-fan cooler.',
           '{"gpu": "GeForce RTX 4060", "memorySize": 8, "memoryType": "GDDR6", "cooler": "Dual fan", "cudaCores": 3072, "wattage": 115}'),
          ('GPU', 'Gigabyte', 'GeForce RTX 4060 Ti Eagle OC 8G', 409.99, 9, 24, 'Triple-fan RTX 4060 Ti for high-refresh 1080p.',
           '{"gpu": "GeForce RTX 4060 Ti", "memorySize": 8, "memoryType": "GDDR6", "cooler": "Triple fan", "cudaCores": 4352, "wattage": 160}'),
          ('GPU', 'Palit', 'GeForce RTX 4070 Dual 12GB', 579.99, 0, 30, 'Efficient 1440p card with 12 GB of GDDR6X.',
           '{"gpu": "GeForce RTX 4070", "memorySize": 12, "memoryType": "GDDR6X", "cooler": "Dual fan", "cudaCores": 5888, "wattage": 200}'),
          ('GPU', 'MSI', 'GeForce RTX 4070 Super Gaming X Slim 12G', 649.99, 7, 36, 'Slim triple-fan card for 1440p at high settings.',
           '{"gpu": "GeForce RTX 4070 Super", "memorySize": 12, "memoryType": "GDDR6X", "cooler": "Triple fan", "cudaCores": 7168, "wattage": 220}'),
          ('GPU', 'ASUS', 'TUF Gaming GeForce RTX 4070 Ti Super OC 16GB', 899.99, 3, 42, 'Durable card with 16 GB for 1440p and 4K.',
           '{"gpu": "GeForce RTX 4070 Ti Super", "memorySize": 16, "memoryType": "GDDR6X", "cooler": "Triple fan", "cudaCores": 8448, "wattage": 285}'),
          ('GPU', 'Gigabyte', 'GeForce RTX 4080 Super Gaming OC 16G', 1149.99, 5, 48, 'High-end card for 4K gaming.',
           '{"gpu": "GeForce RTX 4080 Super", "memorySize": 16, "memoryType": "GDDR6X", "cooler": "Triple fan", "cudaCores": 10240, "wattage": 320}'),
          ('GPU', 'ASUS', 'ROG Strix GeForce RTX 4090 OC 24GB', 2199.99, 2, 54, 'Flagship Ada Lovelace card for 4K and AI workloads.',
           '{"gpu": "GeForce RTX 4090", "memorySize": 24, "memoryType": "GDDR6X", "cooler": "Triple fan", "cudaCores": 16384, "wattage": 450}'),
          ('GPU', 'Zotac', 'Gaming GeForce RTX 5060 Twin Edge 8GB', 319.99, 22, 60, 'Small Blackwell card with DLSS 4 support.',
           '{"gpu": "GeForce RTX 5060", "memorySize": 8, "memoryType": "GDDR7", "cooler": "Dual fan", "cudaCores": 3840, "wattage": 145}'),
          ('GPU', 'MSI', 'GeForce RTX 5060 Ti Gaming OC 16G', 479.99, 11, 66, '16 GB of GDDR7 for 1080p and entry-level 1440p.',
           '{"gpu": "GeForce RTX 5060 Ti", "memorySize": 16, "memoryType": "GDDR7", "cooler": "Triple fan", "cudaCores": 4608, "wattage": 180}'),
          ('GPU', 'Gigabyte', 'GeForce RTX 5070 Windforce OC SFF 12G', 619.99, 13, 1, 'Small-form-factor RTX 5070 for compact 1440p builds.',
           '{"gpu": "GeForce RTX 5070", "memorySize": 12, "memoryType": "GDDR7", "cooler": "Triple fan", "cudaCores": 6144, "wattage": 250}'),
          ('GPU', 'ASUS', 'Prime GeForce RTX 5070 Ti OC 16GB', 929.99, 6, 72, 'RTX 5070 Ti with a compact 2.5-slot cooler.',
           '{"gpu": "GeForce RTX 5070 Ti", "memorySize": 16, "memoryType": "GDDR7", "cooler": "Triple fan", "cudaCores": 8960, "wattage": 300}'),
          ('GPU', 'MSI', 'GeForce RTX 5080 Ventus 3X OC 16G', 1299.99, 4, 78, 'Fast 4K gaming with DLSS 4 frame generation.',
           '{"gpu": "GeForce RTX 5080", "memorySize": 16, "memoryType": "GDDR7", "cooler": "Triple fan", "cudaCores": 10752, "wattage": 360}'),
          ('GPU', 'ASUS', 'ROG Astral GeForce RTX 5090 OC 32GB', 3199.99, 1, 84, 'Quad-fan flagship with 32 GB of GDDR7.',
           '{"gpu": "GeForce RTX 5090", "memorySize": 32, "memoryType": "GDDR7", "cooler": "Quad fan", "cudaCores": 21760, "wattage": 575}'),
          ('GPU', 'Sapphire', 'Pulse Radeon RX 7600 8GB', 269.99, 15, 90, 'Budget-friendly 1080p card with a dual-fan cooler.',
           '{"gpu": "Radeon RX 7600", "memorySize": 8, "memoryType": "GDDR6", "cooler": "Dual fan", "wattage": 165}'),
          ('GPU', 'PowerColor', 'Hellhound Radeon RX 7600 XT 16GB', 339.99, 8, 96, 'Quiet RX 7600 XT with 16 GB of VRAM.',
           '{"gpu": "Radeon RX 7600 XT", "memorySize": 16, "memoryType": "GDDR6", "cooler": "Dual fan", "wattage": 190}'),
          ('GPU', 'XFX', 'Speedster QICK 319 Radeon RX 7700 XT 12GB', 429.99, 0, 102, 'Triple-fan RX 7700 XT for 1440p gaming.',
           '{"gpu": "Radeon RX 7700 XT", "memorySize": 12, "memoryType": "GDDR6", "cooler": "Triple fan", "wattage": 245}'),
          ('GPU', 'Sapphire', 'Nitro+ Radeon RX 7800 XT 16GB', 549.99, 10, 108, 'Premium RX 7800 XT with ARGB lighting.',
           '{"gpu": "Radeon RX 7800 XT", "memorySize": 16, "memoryType": "GDDR6", "cooler": "Triple fan", "wattage": 263}'),
          ('GPU', 'PowerColor', 'Red Devil Radeon RX 7900 XT 20GB', 749.99, 3, 114, '20 GB card for 1440p and 4K gaming.',
           '{"gpu": "Radeon RX 7900 XT", "memorySize": 20, "memoryType": "GDDR6", "cooler": "Triple fan", "wattage": 315}'),
          ('GPU', 'Sapphire', 'Nitro+ Radeon RX 7900 XTX Vapor-X 24GB', 999.99, 2, 120, 'Top RDNA 3 card with vapor chamber cooling.',
           '{"gpu": "Radeon RX 7900 XTX", "memorySize": 24, "memoryType": "GDDR6", "cooler": "Triple fan", "wattage": 355}'),
          ('GPU', 'Gigabyte', 'Radeon RX 9060 XT Gaming OC 16G', 389.99, 12, 126, 'RDNA 4 card with 16 GB for 1080p and 1440p.',
           '{"gpu": "Radeon RX 9060 XT", "memorySize": 16, "memoryType": "GDDR6", "cooler": "Triple fan", "wattage": 160}'),
          ('GPU', 'Sapphire', 'Pulse Radeon RX 9070 16GB', 619.99, 9, 132, 'Efficient RDNA 4 card for 1440p gaming.',
           '{"gpu": "Radeon RX 9070", "memorySize": 16, "memoryType": "GDDR6", "cooler": "Triple fan", "wattage": 220}'),
          ('GPU', 'ASUS', 'TUF Gaming Radeon RX 9070 XT OC 16GB', 769.99, 5, 138, 'RX 9070 XT with FSR 4 support and a sturdy cooler.',
           '{"gpu": "Radeon RX 9070 XT", "memorySize": 16, "memoryType": "GDDR6", "cooler": "Triple fan", "wattage": 304}'),
          ('GPU', 'Intel', 'Arc B580 Limited Edition 12GB', 279.99, 14, 144, 'Battlemage card with 12 GB for 1440p on a budget.',
           '{"gpu": "Arc B580", "memorySize": 12, "memoryType": "GDDR6", "cooler": "Dual fan", "wattage": 190}'),
          ('GPU', 'ASRock', 'Arc A770 Phantom Gaming 16GB OC', 299.99, 0, 150, 'Alchemist card with 16 GB of VRAM.',
           '{"gpu": "Arc A770", "memorySize": 16, "memoryType": "GDDR6", "cooler": "Triple fan", "wattage": 225}'),

          -- Processors
          ('CPU', 'AMD', 'Ryzen 5 5600', 99.99, 25, 13, 'Six-core AM4 processor with a bundled cooler.',
           '{"cores": 6, "threads": 12, "operatingFrequency": 3.5, "turboFrequency": 4.4, "l2CacheMemory": 3, "l3CacheMemory": 32, "integratedGraphics": "None", "cooler": true, "gaming": false}'),
          ('CPU', 'AMD', 'Ryzen 5 7600X', 199.99, 14, 19, 'Six-core AM5 processor for mainstream gaming.',
           '{"cores": 6, "threads": 12, "operatingFrequency": 4.7, "turboFrequency": 5.3, "l2CacheMemory": 6, "l3CacheMemory": 32, "integratedGraphics": "AMD Radeon Graphics", "cooler": false, "gaming": true}'),
          ('CPU', 'AMD', 'Ryzen 7 7800X3D', 369.99, 4, 25, '3D V-Cache gaming processor with 96 MB of L3.',
           '{"cores": 8, "threads": 16, "operatingFrequency": 4.2, "turboFrequency": 5.0, "l2CacheMemory": 8, "l3CacheMemory": 96, "integratedGraphics": "AMD Radeon Graphics", "cooler": false, "gaming": true}'),
          ('CPU', 'AMD', 'Ryzen 7 9800X3D', 499.99, 6, 3, 'Zen 5 gaming processor with 3D V-Cache.',
           '{"cores": 8, "threads": 16, "operatingFrequency": 4.7, "turboFrequency": 5.2, "l2CacheMemory": 8, "l3CacheMemory": 96, "integratedGraphics": "AMD Radeon Graphics", "cooler": false, "gaming": true}'),
          ('CPU', 'Intel', 'Core i5-14600K', 249.99, 10, 31, 'Unlocked 14-core processor for gaming and streaming.',
           '{"cores": 14, "threads": 20, "operatingFrequency": 3.5, "turboFrequency": 5.3, "l2CacheMemory": 20, "l3CacheMemory": 24, "integratedGraphics": "Intel UHD Graphics 770", "cooler": false, "gaming": true}'),
          ('CPU', 'Intel', 'Core Ultra 7 265K', 329.99, 0, 37, '20-core Arrow Lake processor for the LGA1851 socket.',
           '{"cores": 20, "threads": 20, "operatingFrequency": 3.9, "turboFrequency": 5.5, "l2CacheMemory": 36, "l3CacheMemory": 30, "integratedGraphics": "Intel Graphics", "cooler": false, "gaming": false}'),

          -- RAM
          ('RAM', 'Kingston', 'FURY Beast 32GB (2x16GB) DDR5 6000 CL30', 109.99, 30, 43, 'Dual-channel DDR5 kit with EXPO and XMP profiles.',
           '{"type": "DDR5", "capacity": 32, "latency": "CL30", "maxFrequency": 6000, "voltage": 1.35}'),
          ('RAM', 'Corsair', 'Vengeance RGB 32GB (2x16GB) DDR5 6400 CL32', 129.99, 12, 49, 'DDR5 kit with RGB lighting.',
           '{"type": "DDR5", "capacity": 32, "latency": "CL32", "maxFrequency": 6400, "voltage": 1.4}'),
          ('RAM', 'G.Skill', 'Trident Z5 Neo RGB 64GB (2x32GB) DDR5 6000 CL30', 219.99, 3, 55, '64 GB kit tuned for AMD Ryzen.',
           '{"type": "DDR5", "capacity": 64, "latency": "CL30", "maxFrequency": 6000, "voltage": 1.4}'),
          ('RAM', 'Kingston', 'FURY Beast 16GB (2x8GB) DDR4 3200 CL16', 44.99, 40, 61, 'Affordable DDR4 kit for AM4 and older Intel builds.',
           '{"type": "DDR4", "capacity": 16, "latency": "CL16", "maxFrequency": 3200, "voltage": 1.35}'),

          -- SSD
          ('SSD', 'Samsung', '990 Pro 2TB', 179.99, 16, 6, 'PCIe 4.0 NVMe drive for gaming and content creation.',
           '{"readingSpeed": 7450, "writingSpeed": 6900, "capacity": 2000, "interface": "M.2 PCIe 4.0 x4", "protocol": "NVMe"}'),
          ('SSD', 'WD', 'Black SN850X 1TB', 99.99, 20, 67, 'Fast PCIe 4.0 drive for gaming PCs and consoles.',
           '{"readingSpeed": 7300, "writingSpeed": 6300, "capacity": 1000, "interface": "M.2 PCIe 4.0 x4", "protocol": "NVMe"}'),
          ('SSD', 'Kingston', 'NV3 1TB', 64.99, 35, 73, 'Budget PCIe 4.0 NVMe drive.',
           '{"readingSpeed": 6000, "writingSpeed": 4000, "capacity": 1000, "interface": "M.2 PCIe 4.0 x4", "protocol": "NVMe"}'),
          ('SSD', 'Samsung', '870 EVO 1TB', 84.99, 0, 79, '2.5-inch SATA drive for upgrading older PCs and laptops.',
           '{"readingSpeed": 560, "writingSpeed": 530, "capacity": 1000, "interface": "SATA III", "protocol": "AHCI"}'),

          -- Hard disks
          ('HDD', 'Seagate', 'BarraCuda 2TB', 64.99, 18, 85, '3.5-inch desktop drive for bulk storage.',
           '{"rpm": 7200, "capacity": 2000}'),
          ('HDD', 'WD', 'Red Plus 4TB', 109.99, 5, 91, 'NAS drive built for 24/7 operation.',
           '{"rpm": 5400, "capacity": 4000}'),

          -- Motherboards
          ('MOTHERBOARD', 'MSI', 'MAG B650 Tomahawk WiFi', 199.99, 8, 97, 'ATX AM5 board with Wi-Fi 6E and 2.5G LAN.',
           '{"chipset": "B650", "cpuType": "AMD AM5", "memorySupported": "DDR5", "ramSlots": 4, "m2Slots": 3, "pcieSlots": 3, "sataSlots": 6, "wifi": true}'),
          ('MOTHERBOARD', 'Gigabyte', 'B550 Aorus Elite V2', 119.99, 0, 103, 'ATX AM4 board for Ryzen 3000 and 5000 processors.',
           '{"chipset": "B550", "cpuType": "AMD AM4", "memorySupported": "DDR4", "ramSlots": 4, "m2Slots": 2, "pcieSlots": 3, "sataSlots": 6, "wifi": false}'),
          ('MOTHERBOARD', 'ASUS', 'ROG Strix B760-F Gaming WiFi', 219.99, 4, 109, 'ATX LGA1700 board with DDR5 and Wi-Fi 6E.',
           '{"chipset": "B760", "cpuType": "Intel LGA1700", "memorySupported": "DDR5", "ramSlots": 4, "m2Slots": 3, "pcieSlots": 2, "sataSlots": 4, "wifi": true}'),

          -- Power supplies
          ('PSU', 'Corsair', 'RM850e 850W', 119.99, 11, 115, 'Fully modular ATX 3.1 power supply.',
           '{"type": "ATX 3.1", "energyEfficiency": "80 Plus Gold", "maximumPower": 850, "size": "ATX", "modular": "Full"}'),
          ('PSU', 'be quiet!', 'Pure Power 12 M 750W', 99.99, 9, 121, 'Quiet, fully modular ATX 3.0 power supply.',
           '{"type": "ATX 3.0", "energyEfficiency": "80 Plus Gold", "maximumPower": 750, "size": "ATX", "modular": "Full"}'),

          -- PC cases
          ('PC_CASE', 'Lian Li', 'Lancool 216 RGB', 99.99, 7, 127, 'High-airflow mid tower with two 160 mm front fans.',
           '{"type": "Mid Tower", "material": "Steel, tempered glass", "rgb": true, "maxGpuLength": 392, "maxCpuCoolerHeight": 180, "withPowerSupply": false, "fans": true}'),
          ('PC_CASE', 'Fractal Design', 'North', 139.99, 3, 133, 'Mid tower with a real walnut front panel.',
           '{"type": "Mid Tower", "material": "Steel, wood, mesh", "rgb": false, "maxGpuLength": 355, "maxCpuCoolerHeight": 170, "withPowerSupply": false, "fans": true}'),

          -- Fans and coolers
          ('FANS_COOLERS', 'Noctua', 'NH-D15 chromax.black', 119.99, 6, 139, 'Dual-tower air cooler with two 140 mm fans.',
           '{"type": "Air cooler", "tdp": 250, "fanSize": 140, "rgb": false, "powerConnector": "4-pin PWM"}'),
          ('FANS_COOLERS', 'Arctic', 'Liquid Freezer III 360', 99.99, 10, 145, '360 mm all-in-one liquid cooler.',
           '{"type": "AIO liquid cooler", "tdp": 300, "fanSize": 120, "rgb": false, "powerConnector": "4-pin PWM"}'),

          -- Monitors
          ('MONITOR', 'LG', 'UltraGear 27GS95QE', 699.99, 4, 4, '26.5-inch OLED gaming monitor with a 240 Hz refresh rate.',
           '{"diagonal": 26.5, "resolution": "2560x1440", "refreshRate": 240, "responseTime": 0.03, "panel": "OLED", "aspectRatio": "16:9"}'),
          ('MONITOR', 'Dell', 'S2721DGF', 279.99, 9, 151, '27-inch 1440p IPS monitor for gaming.',
           '{"diagonal": 27, "resolution": "2560x1440", "refreshRate": 165, "responseTime": 1, "panel": "IPS", "aspectRatio": "16:9"}'),
          ('MONITOR', 'ASUS', 'TUF Gaming VG249Q3A', 129.99, 21, 157, '24-inch Full HD monitor with a 180 Hz refresh rate.',
           '{"diagonal": 23.8, "resolution": "1920x1080", "refreshRate": 180, "responseTime": 1, "panel": "IPS", "aspectRatio": "16:9"}'),
          ('MONITOR', 'Samsung', 'Odyssey G5 S34C500', 349.99, 0, 163, '34-inch curved ultrawide for games and productivity.',
           '{"diagonal": 34, "resolution": "3440x1440", "refreshRate": 165, "responseTime": 1, "panel": "VA", "aspectRatio": "21:9"}'),

          -- Keyboards
          ('KEYBOARD', 'Keychron', 'K2 Pro', 109.99, 13, 8, 'Compact 75% wireless mechanical keyboard with hot-swappable switches.',
           '{"type": "Wireless", "keySwitch": "Gateron G Pro Red", "mechanical": true, "size": "75%"}'),
          ('KEYBOARD', 'Razer', 'BlackWidow V4', 169.99, 6, 169, 'Full-size mechanical gaming keyboard with macro keys.',
           '{"type": "Wired", "keySwitch": "Razer Green", "mechanical": true, "size": "Full size"}'),
          ('KEYBOARD', 'Logitech', 'MX Keys S', 109.99, 17, 175, 'Low-profile wireless keyboard for office work.',
           '{"type": "Wireless", "keySwitch": "Scissor", "mechanical": false, "size": "Full size"}'),

          -- Mice
          ('MICE', 'Logitech', 'G Pro X Superlight 2', 149.99, 8, 181, 'Ultralight wireless esports mouse.',
           '{"type": "Wireless", "dpiSpeed": 32000, "gaming": true, "buttons": 5, "silent": false, "shape": "Symmetrical"}'),
          ('MICE', 'Razer', 'DeathAdder V3', 79.99, 0, 187, 'Lightweight wired mouse with an ergonomic shape.',
           '{"type": "Wired", "dpiSpeed": 30000, "gaming": true, "buttons": 6, "silent": false, "shape": "Ergonomic (right-handed)"}'),
          ('MICE', 'Logitech', 'MX Master 3S', 99.99, 15, 193, 'Quiet-click productivity mouse with fast scrolling.',
           '{"type": "Wireless", "dpiSpeed": 8000, "gaming": false, "buttons": 7, "silent": true, "shape": "Ergonomic (right-handed)"}'),

          -- Laptops
          ('LAPTOP', 'Lenovo', 'Legion 5 16IRX9', 1399.99, 5, 5, '16-inch gaming laptop with an RTX 4060 and a 165 Hz screen.',
           '{"diagonal": 16, "resolution": "2560x1600", "refreshRate": 165, "panel": "IPS", "cpuType": "Intel Core i7-14650HX", "gpuType": "GeForce RTX 4060 Laptop", "ram": 16, "ssd": 1000, "batteryCapacity": 80, "keyboardType": "Backlit, RGB", "operatingSystem": "Windows 11 Home", "gaming": true}'),
          ('LAPTOP', 'Apple', 'MacBook Air 13 M3 16GB/512GB', 1299.99, 7, 199, 'Thin, fanless laptop with all-day battery life.',
           '{"diagonal": 13.6, "resolution": "2560x1664", "refreshRate": 60, "panel": "IPS", "cpuType": "Apple M3", "gpuType": "Apple M3 10-core GPU", "ram": 16, "ssd": 512, "batteryCapacity": 52.6, "keyboardType": "Backlit", "operatingSystem": "macOS", "gaming": false}'),
          ('LAPTOP', 'ASUS', 'Vivobook 15 X1504VA', 599.99, 12, 205, 'Everyday 15.6-inch laptop for school and office.',
           '{"diagonal": 15.6, "resolution": "1920x1080", "refreshRate": 60, "panel": "IPS", "cpuType": "Intel Core i5-1335U", "gpuType": "Intel Iris Xe Graphics", "ram": 16, "ssd": 512, "batteryCapacity": 42, "keyboardType": "Standard", "operatingSystem": "Windows 11 Home", "gaming": false}'),

          -- Desktop PCs
          ('DESKTOP_PC', 'Lenovo', 'Legion Tower 5 Gen 8', 1699.99, 3, 211, 'Gaming desktop with a Ryzen 7 and an RTX 4070.',
           '{"cpuType": "AMD Ryzen 7 7700", "gpuType": "GeForce RTX 4070", "memoryType": "DDR5", "memoryCapacity": 32, "ssd": 1000, "operatingSystem": "Windows 11 Home"}'),
          ('DESKTOP_PC', 'HP', 'Pro Tower 290 G9', 649.99, 9, 217, 'Reliable office desktop with an Intel Core i5.',
           '{"cpuType": "Intel Core i5-12500", "gpuType": "Intel UHD Graphics 770", "memoryType": "DDR4", "memoryCapacity": 16, "ssd": 512, "hdd": 1000, "operatingSystem": "Windows 11 Pro"}'),

          -- Mobile phones
          ('MOBILE_PHONE', 'Samsung', 'Galaxy S25 12/256GB', 899.99, 19, 2, 'Compact flagship with Galaxy AI features.',
           '{"displaySize": 6.2, "panel": "Dynamic AMOLED 2X", "ram": 12, "storage": 256, "rearCamera": 50, "frontCamera": 12, "operatingSystem": "Android 15"}'),
          ('MOBILE_PHONE', 'Apple', 'iPhone 16 128GB', 929.99, 10, 223, 'iPhone with the A18 chip and a Camera Control button.',
           '{"displaySize": 6.1, "panel": "OLED", "ram": 8, "storage": 128, "rearCamera": 48, "frontCamera": 12, "operatingSystem": "iOS 18"}'),
          ('MOBILE_PHONE', 'Xiaomi', 'Redmi Note 14 Pro 8/256GB', 349.99, 0, 229, 'Mid-range phone with a 200 MP main camera.',
           '{"displaySize": 6.67, "panel": "AMOLED", "ram": 8, "storage": 256, "rearCamera": 200, "frontCamera": 32, "operatingSystem": "Android 14"}'),

          -- Tablets
          ('TABLET', 'Apple', 'iPad Air 11 M3 128GB Wi-Fi', 699.99, 6, 235, '11-inch tablet with the Apple M3 chip.',
           '{"resolution": "2360x1640", "panel": "IPS", "ram": 8, "storage": 128, "batteryCapacity": 7600, "gps": false}'),
          ('TABLET', 'Samsung', 'Galaxy Tab S9 FE 6/128GB Wi-Fi', 399.99, 11, 241, '10.9-inch tablet with an S Pen in the box.',
           '{"resolution": "2304x1440", "panel": "LCD", "ram": 6, "storage": 128, "batteryCapacity": 8000, "gps": false}'),

          -- TVs
          ('TV', 'LG', 'OLED55C4', 1399.99, 4, 247, '55-inch 4K OLED TV with a 144 Hz panel.',
           '{"diagonal": 55, "resolution": "3840x2160", "refreshRate": 144, "panel": "OLED", "operatingSystem": "webOS", "hdmiPorts": 4}'),
          ('TV', 'TCL', '50P755', 349.99, 13, 253, '50-inch 4K TV with Google TV.',
           '{"diagonal": 50, "resolution": "3840x2160", "refreshRate": 60, "panel": "LED", "operatingSystem": "Google TV", "hdmiPorts": 3}'),

          -- Headsets
          ('HEADSET', 'Sony', 'WH-1000XM5', 349.99, 9, 7, 'Wireless over-ear headphones with active noise cancelling.',
           '{"type": "Over-ear", "wireless": true, "connector": "Bluetooth, 3.5 mm", "noiseCancelling": true, "microphone": true}'),
          ('HEADSET', 'HyperX', 'Cloud III', 89.99, 2, 259, 'Wired gaming headset with a detachable microphone.',
           '{"type": "Over-ear", "wireless": false, "connector": "3.5 mm, USB-C", "noiseCancelling": false, "microphone": true}'),

          -- Speakers
          ('SPEAKERS', 'Logitech', 'Z407', 79.99, 14, 265, '2.1 computer speakers with a wireless control dial.',
           '{"type": "Computer speakers", "power": 40, "soundSystem": "2.1", "port": true, "usb": true, "usbc": false, "reach": "20 m"}'),
          ('SPEAKERS', 'JBL', 'Charge 5', 149.99, 8, 271, 'Portable waterproof Bluetooth speaker with a built-in power bank.',
           '{"type": "Portable", "power": 40, "soundSystem": "Mono", "port": false, "usb": true, "usbc": true, "reach": "10 m"}'),

          -- Printers
          ('PRINTERS', 'HP', 'LaserJet M209dw', 149.99, 6, 277, 'Compact monochrome laser printer with Wi-Fi.',
           '{"type": "Laser", "printColor": "Monochrome", "printingSpeed": 30, "doublePrint": true, "fax": false, "format": "A4"}'),
          ('PRINTERS', 'Epson', 'EcoTank L3250', 189.99, 10, 283, 'Ink tank printer, scanner and copier with a low cost per page.',
           '{"type": "Ink tank", "printColor": "Color", "printingSpeed": 10, "doublePrint": false, "fax": false, "format": "A4"}'),

          -- Scanners
          ('SCANNERS', 'Canon', 'CanoScan LiDE 300', 79.99, 7, 289, 'Slim USB-powered flatbed scanner.',
           '{"connection": "USB", "supportedOS": "Windows, macOS", "format": "A4", "scanTechnology": "Flatbed", "sensorType": "CIS"}'),

          -- Cables
          ('CABLES', 'UGREEN', 'USB-C to USB-C cable 100W 2m', 12.99, 60, 295, 'Braided cable for charging laptops and phones.',
           '{"type": "USB-C to USB-C", "length": 2}'),
          ('CABLES', 'Belkin', 'Ultra High Speed HDMI 2.1 cable 2m', 29.99, 25, 301, 'Certified cable for 4K at 120 Hz.',
           '{"type": "HDMI 2.1", "length": 2}')
     ) AS v (spec_type, manufacturer, name, price, stock, hours_ago, description, specs);