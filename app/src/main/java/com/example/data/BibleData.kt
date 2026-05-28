package com.example.data

data class BibleVerse(
    val text: String,
    val reference: String,
    val explanation: String,
    val verseText: String = text // Secure dual compatibility for text / verseText lines
)

data class BibleCategory(
    val id: String,
    val name: String,
    val iconName: String, // spa, heart_broken, payments, groups, explore
    val description: String,
    val verses: List<BibleVerse>
) {
    val title: String get() = name
    val explanation: String get() = description
}

object BibleData {
    val categories = listOf(
        BibleCategory(
            id = "anxiety",
            name = "Overcoming Anxiety",
            iconName = "spa",
            description = "Find deep rest and calm when worries attempt to capture your mind.",
            verses = listOf(
                BibleVerse(
                    text = "Do not be anxious about anything, but in every situation, by prayer and petition, with thanksgiving, present your requests to God. And the peace of God, which transcends all understanding, will guard your hearts and your minds.",
                    reference = "Philippians 4:6-7",
                    explanation = "An invitation to exchange our worries for tranquil gratitude through open-hearted prayers."
                ),
                BibleVerse(
                    text = "Cast all your anxiety on him because he cares for you.",
                    reference = "1 Peter 5:7",
                    explanation = "A simple reminder that you do not have to carry your burdens alone. God's shoulders are wide."
                ),
                BibleVerse(
                    text = "Peace I leave with you; my peace I give you. I do not give to you as the world gives. Do not let your hearts be troubled and do not be afraid.",
                    reference = "John 14:27",
                    explanation = "Divine comfort offered directly by Christ to soothe troubled, panicked minds."
                )
            )
        ),
        BibleCategory(
            id = "grief",
            name = "Comfort in Grief",
            iconName = "heart_broken",
            description = "Comfort when navigating deep sorrow and mourning.",
            verses = listOf(
                BibleVerse(
                    text = "The Lord is close to the brokenhearted and saves those who are crushed in spirit.",
                    reference = "Psalm 34:18",
                    explanation = "A reassurance of God's physical proximity and tender care during our deepest grief."
                ),
                BibleVerse(
                    text = "He will wipe every tear from their eyes. There will be no more death or mourning or crying or pain, for the old order of things has passed away.",
                    reference = "Revelation 21:4",
                    explanation = "An eternal hope and assurance of final complete healing, restoration, and comfort."
                ),
                BibleVerse(
                    text = "Blessed are those who mourn, for they will be comforted.",
                    reference = "Matthew 5:4",
                    explanation = "Grief is seen, honored, and met with the promise of eternal spiritual solace."
                )
            )
        ),
        BibleCategory(
            id = "financial",
            name = "Financial Struggles",
            iconName = "payments",
            description = "Hope and direction when navigating lack, debt, and security worries.",
            verses = listOf(
                BibleVerse(
                    text = "And my God will meet all your needs according to the riches of his glory in Christ Jesus.",
                    reference = "Philippians 4:19",
                    explanation = "A declaration of absolute supply and support for all your needs from heavenly riches."
                ),
                BibleVerse(
                    text = "The Lord is my shepherd, I lack nothing. He makes me lie down in green pastures, he leads me beside quiet waters.",
                    reference = "Psalm 23:1-2",
                    explanation = "A comforting picture of the Good Shepherd actively tending, feeding, and resting his flock."
                ),
                BibleVerse(
                    text = "But seek first his kingdom and his righteousness, and all these things will be given to you as well.",
                    reference = "Matthew 6:33",
                    explanation = "Prioritizing your heart's focus on righteousness aligns your life for divine provision."
                )
            )
        ),
        BibleCategory(
            id = "relationships",
            name = "Healing Relationships",
            iconName = "groups",
            description = "Wisdom and patience when suffering conflict, loneliness, or broken bonds.",
            verses = listOf(
                BibleVerse(
                    text = "Be completely humble and gentle; be patient, bearing with one another in love. Make every effort to keep the unity of the Spirit through the bond of peace.",
                    reference = "Ephesians 4:2-3",
                    explanation = "Practical instruction on humility, patience, and love to preserve peace and resolve friction."
                ),
                BibleVerse(
                    text = "Above all, love each other deeply, because love covers over a multitude of sins.",
                    reference = "1 Peter 4:8",
                    explanation = "Deep love acts as a protective shield that buffers human flaws and mistakes."
                ),
                BibleVerse(
                    text = "A new command I give you: Love one another. As I have loved you, so you must love one another.",
                    reference = "John 13:34",
                    explanation = "The standard of love established by Christ to model reconciliation and community."
                )
            )
        ),
        BibleCategory(
            id = "purpose",
            name = "Finding Purpose",
            iconName = "explore",
            description = "Guidance when feeling lost, directionless, or confused about calling.",
            verses = listOf(
                BibleVerse(
                    text = "For I know the plans I have for you,” declares the Lord, “plans to prosper you and not to harm you, plans to give you hope and a future.",
                    reference = "Jeremiah 29:11",
                    explanation = "An eternal statement of God's beautiful intentionality and positive outline for your tomorrow."
                ),
                BibleVerse(
                    text = "Trust in the Lord with all your heart and lean not on your own understanding; in all your ways submit to him, and he will make your paths straight.",
                    reference = "Proverbs 3:5-6",
                    explanation = "Surrendering intellectual control and relying on divine navigation ensures straight paths."
                ),
                BibleVerse(
                    text = "For we are God’s handiwork, created in Christ Jesus to do good works, which God prepared in advance for us to do.",
                    reference = "Ephesians 2:10",
                    explanation = "Your life is an intentional masterpiece crafted on purpose for a predetermined positive influence."
                )
            )
        )
    )

    fun getDailyVerse(day: Int): BibleVerse {
        val allVerses = categories.flatMap { it.verses }
        // Simple modulo index to cycle through verses dynamically
        val index = (day - 1).coerceAtLeast(0) % allVerses.size
        return allVerses[index]
    }
}
