package com.lsagwityi.cybersafecheck

object RiskLab  {
    val riskItems= mutableListOf(
        RiskItem(
            questions = "I reuse the same password on more than one site.",
            category= RiskCategory.Passwords,
            explanations = "Reusing the same password can make multiple accounts at risk. "+ "If one website is breached, attackers may try the same password "
                    + "on your other accounts."
        ),

        RiskItem(
            questions = "I use passwords that are easy to guess, such as my name or birthday.",
            category = RiskCategory.Passwords,
            explanations = "Personal information such as names, birthdays, or simple words "
                    + "can make passwords easier for attackers to guess."
        ),

        RiskItem(
            questions = "I have accepted a friend request from someone I do not know.",
            category = RiskCategory.SocialMedia,
            explanations = "Accepting requests from strangers can expose your profile and "
                    + "personal information to people whose identity you cannot verify."
        ),

        RiskItem(
            questions = "I share personal information publicly on social media.",
            category = RiskCategory.SocialMedia,
            explanations = "Sharing information such as your location, school details, "
                    + "phone number, or daily activities can give strangers information "
                    + "that could be misused."
        ),

        RiskItem(
            questions = "I click links in messages without checking where they came from.",
            category = RiskCategory.Scams,
            explanations = "Unexpected links can lead to phishing websites or other scams. "
                    + "Checking the sender and destination before clicking can reduce this risk."
        ),

        RiskItem(
            questions = "I have entered my login details after following a link in an unexpected message.",
            category = RiskCategory.Scams,
            explanations = "Scammers can create fake login pages that look like legitimate "
                    + "websites. Entering your credentials on these pages can expose your account."
        ),

        RiskItem(
            questions = "I have received or shared hurtful messages about another person online.",
            category = RiskCategory.Cyberbullying,
            explanations = "Hurtful messages, posts, or images can cause harm and may contribute "
                    + "to cyberbullying. Think carefully before sending or sharing content about others."
        ),

        RiskItem(
            questions = "I have ignored someone being bullied online instead of reporting it.",
            category = RiskCategory.Cyberbullying,
            explanations = "Reporting harmful content to the appropriate platform or a trusted "
                    + "person can help address cyberbullying and protect people from further harm."
        ),

        RiskItem(
            questions = "I use the same password for my email and other important accounts.",
            category = RiskCategory.Passwords,
            explanations = "Your email account can be especially important because it may be used "
                    + "to reset passwords for other services. Reusing its password increases the impact "
                    + "if that password is exposed."
        ),

        RiskItem(
            questions = "I post information online without checking who can see it.",
            category = RiskCategory.SocialMedia,
            explanations = "Information shared online can sometimes reach a much larger audience "
                    + "than expected. Checking privacy and audience settings can reduce oversharing."
        )
    )
}