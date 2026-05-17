package com.raithavarta.data

object SeedData {
    fun tips(): List<Tip> {
        val now = System.currentTimeMillis()
        return listOf(
            Tip(
                title = "Best Time for Watering",
                body = "Water crops between 6 AM and 7 AM when the soil is cool and the wind is calm. Early watering helps roots absorb moisture better, reduces evaporation loss, and gives plants a healthy start to the day.",
                imageUrl = "https://images.unsplash.com/photo-1585314062340-f1a5a7c9328d?q=80&w=400",
                cropType = "All",
                source = "Verified by Agriculture Expert",
                createdDate = now - 1000
            ),

            Tip(
                title = "Paddy Pest Control",
                body = "Mix neem oil at a 5 percent concentration and spray in the evening when beneficial insects are less active. This helps control stem borers and leaf folders. Repeat after rainfall so the protective layer stays effective.",
                imageUrl = "https://images.unsplash.com/photo-1530507629858-e4977d30e9e0?q=80&w=400",
                cropType = "Paddy",
                source = "KVK Shivamogga",
                createdDate = now - 2000
            ),

            Tip(
                title = "ಹವಾಮಾನ ಮುನ್ನೆಚ್ಚರಿಕೆ (Weather Alert)",
                body = "ಮುಂದಿನ 24 ಗಂಟೆಗಳಲ್ಲಿ ಭಾರೀ ಮಳೆಯ ಮುನ್ಸೂಚನೆ ಇದೆ. ಹೊಲವನ್ನು ಪರಿಶೀಲಿಸಿ, ರಸಗೊಬ್ಬರ ಸಿಂಪಡಣೆಯನ್ನು ಮುಂದೂಡಿ, ಮತ್ತು ನೀರು ನಿಲ್ಲುವ ಸಾಧ್ಯತೆ ಇರುವ ಭಾಗಗಳಲ್ಲಿ ನಿಕಾಸಿಯನ್ನು ತೆರವುಗೊಳಿಸಿ. (Heavy rain is expected within 24 hours. Check the field, postpone fertilizer spraying, and clear drainage channels.)",
                imageUrl = "https://images.unsplash.com/photo-1514632595863-6d56141ee94e?q=80&w=400",
                cropType = "All",
                source = "Weather Department",
                createdDate = now - 500
            ),

            Tip(
                title = "Coconut Fertilizer Ring",
                body = "Apply fertilizer in a circular trench about 1.5 meters from the trunk. Place the nutrients near active feeder roots, cover them lightly with soil, and irrigate afterward so the fertilizer reaches the root zone quickly.",
                imageUrl = "https://images.unsplash.com/photo-1591193512858-12ee2a13827d?q=80&w=400",
                cropType = "Coconut",
                source = "Coconut Development Board",
                createdDate = now - 3000
            ),

            Tip(
                title = "ಬೆಳೆ ಸಂರಕ್ಷಣೆ (Crop Protection)",
                body = "ಕೀಟಗಳ ಹಾವಳಿ ತಡೆಗಟ್ಟಲು ಬೇವಿನ ಎಣ್ಣೆಯನ್ನು ನೀರಿನಲ್ಲಿ ಮಿಶ್ರಣ ಮಾಡಿ ಸಿಂಪಡಿಸಿ. ಬೆಳಗ್ಗೆ ಅಥವಾ ಸಂಜೆ ಸಿಂಪಡಿಸಿದರೆ ಉತ್ತಮ ಫಲಿತಾಂಶ ಸಿಗುತ್ತದೆ. (Mix neem oil with water and spray to prevent pest attacks. Spraying in the morning or evening gives better coverage and eco-friendly protection.)",
                imageUrl = "https://images.unsplash.com/photo-1585314062340-f1a5a7c9328d?q=80&w=400",
                cropType = "All",
                source = "ಕೃಷಿ ವಿಜ್ಞಾನ ಕೇಂದ್ರ (KVK)",
                createdDate = now - 3500
            ),

            Tip(
                title = "Farmer Ramesh's Success",
                body = "Ramesh from Belagavi followed a consistent early-morning watering schedule for three months, combined with soil moisture checks before every irrigation. His paddy crop showed stronger tillering, better grain filling, and visibly lower water consumption by harvest time.",
                imageUrl = "https://images.unsplash.com/photo-1500382017468-9049fed747ef?q=80&w=400",
                cropType = "Paddy",
                source = "Success Story",
                isSuccessStory = true,
                farmerName = "Ramesh Kumar",
                resultText = "+20% yield, -30% water use",
                createdDate = now - 11000
            ),

            Tip(
                title = "Tomato Staking",
                body = "Stake tomato plants when they reach about 30 cm height so the main stem stays upright. Use soft ties, keep airflow open, and remove weak side shoots early. The plant stays healthier, fruit rot is reduced, and clusters become easier to harvest.",
                imageUrl = "https://images.unsplash.com/photo-1592841200221-a6898f307baa?q=80&w=400",
                cropType = "Tomato",
                source = "Verified by Agriculture Expert",
                createdDate = now - 4000
            ),

            Tip(
                title = "Vegetable Mulching",
                body = "Add dry leaves or straw around vegetable beds to create a protective mulch layer. It keeps the soil moist for longer, reduces weed growth, protects roots from heat, and improves the overall texture of the soil over time.",
                imageUrl = "https://images.unsplash.com/photo-1523348837708-15d4a09cfac2?q=80&w=400",
                cropType = "Vegetables",
                source = "Horticulture Officer",
                createdDate = now - 5000
            ),

            Tip(
                title = "Farmer Lakshmi's Tomato Method",
                body = "Lakshmi used staking and mulching together in her tomato plot and monitored the crop every few days for pests and moisture loss. Fruit damage reduced, plant vigor improved, and the share of marketable produce increased noticeably during the season.",
                imageUrl = "https://images.unsplash.com/photo-1592841200221-a6898f307baa?q=80&w=400",
                cropType = "Tomato",
                source = "Success Story",
                isSuccessStory = true,
                farmerName = "Lakshmi Devi",
                resultText = "+18% marketable fruits",
                createdDate = now - 18000
            ),

            Tip(
                title = "Soil Test First",
                body = "Test the soil before applying any major fertilizer dose. A simple soil analysis tells you which nutrients are missing, prevents overuse of fertilizer, saves money, and supports balanced root and leaf growth throughout the season.",
                imageUrl = "https://images.unsplash.com/photo-1464226184884-fa280b87c399?q=80&w=400",
                cropType = "All",
                source = "Soil Health Card Team",
                createdDate = now - 17000
            )
        )
    }
}
