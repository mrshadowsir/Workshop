package com.tanu.alarm.ui

import java.util.Calendar

object Messages {
    val daily = listOf(
        "Aaj ka din tumhari muskaan se shuru hota hai 🌸",
        "Tum uthogi to meri duniya roshan hogi ☀️",
        "Good morning meri jaan, aaj bhi tum sabse pyaari ho 💗",
        "Aaj kuch bhi ho, yaad rakhna: main tumhare saath hoon 🤍",
        "Tumhari ek smile se mera pura din ban jaata hai 😊",
        "Uth jao Tanvi, duniya tumhara intezaar kar rahi hai ✨",
        "Aaj tum aur bhi khoobsurat lag rahi hogi 🌷",
        "Tumhari hasi meri favourite alarm tune hai 🎶",
        "Chai/coffee pe aaj bhi tumhari yaad aayegi ☕",
        "Aaj ka goal: khud ko pyaar karna 💞",
        "Tum meri sabse achhi subah ho 🌅",
        "Aaj tum jo bhi karogi, kamaal karogi 🌟",
        "Neend se jaago, sapne sach karne ka time hai 🦋",
        "Tumhare bina subah adhoori hai 🥺",
        "Aaj bhi tumhe bahut saara pyaar bhejta hoon 💌",
        "Tum meri duniya ka sabse pyaara hissa ho 🌍",
        "Aaj paani zyada piyo aur muskurao 💧",
        "Tum strong ho, smart ho, aur bahut special ho 👑",
        "Har subah tumhe yaad karna meri aadat hai 💭",
        "Aaj ka din tumhare naam 🌈",
        "Khud ka khayal rakhna, tum mere liye bahut keemti ho 🧸",
        "Tumhari awaaz sunke din achha ho jaata hai 🎧",
        "Aaj bhi tum meri fav person ho 💘",
        "Tum hansogi to phool bhi sharma jayenge 🌺",
        "Chalo uth jao, main tumhari good morning wait kar raha hoon 📱",
        "Tumhari har subah khushiyon se bhari ho 🎀",
        "Aaj thoda extra pyaar tumhare liye 💗💗",
        "Tum hi meri sabse badi khushi ho 🍓",
        "Aaj kuch naya seekho, kuch naya muskurao 📚",
        "Tum jaisi koi nahi, na tha, na hogi 💫",
        "Mera din tab shuru hota hai jab tum uthti ho 🌤️",
        "Aaj bhi tumpe garv hai mujhe 🏆",
        "Tumhari wajah se zindagi pyaari lagti hai 🎡",
        "Subah ho gayi, ab meri princess uth jao 👸",
        "Jo bhi ho, tum akeli nahi ho 🤝",
        "Aaj ka din tumhare liye lucky hai 🍀",
        "Tumhare sapne bade hain, aur main unke saath hoon 🚀",
        "Ek pyaari si hug bhej raha hoon 🤗",
        "Tum meri subah, meri shaam, meri sab kuch 🌙",
        "Aaj khud ko ek compliment do 🪞",
        "Tumhari muskaan duniya ki sabse sundar cheez hai 😍",
        "Bas itna yaad rakhna: tum kaafi ho, bahut ho 💖",
        "Aaj ka din shaandaar hoga, bharosa rakho 🌻",
        "Tum mere liye roz ek nayi wajah ho khush hone ki 🎈",
        "Tanvi, tum meri favourite habit ho 🫶",
        "Aaj bhi saath hain, hamesha saath rahenge 💍",
        "Uth jao, aaj tumhe bahut saara pyaar milne wala hai 💝",
        "Tumhari ek 'good morning' meri energy hai ⚡",
        "Aaj tum sirf muskurao, baaki sab main sambhal lunga 😌",
        "Tum meri zindagi ka sabse pyaara alarm ho ⏰💗"
    )

    val sweet = listOf(
        "Shabaash meri jaan! Aaj ka din shaandaar hoga 💗",
        "Uth gayi meri princess! Ab ek pyaari si smile do 😊",
        "Good morning Tanvi, tum kamaal ho ✨",
        "Aaj bhi tum jeet gayi, alarm haar gaya 🏆",
        "Ab tayyar ho jao, duniya tumhe dekhne wali hai 🌸",
        "Love you Tanvi, aaj ka din khoobsurat banao 🌷",
        "Tum jaag gayi, meri subah ho gayi ☀️",
        "Bahut pyaara kaam kiya, ab chai pi lo ☕",
        "Hug bhej raha hoon, pakad lo 🤗",
        "Aaj tumhare liye sirf achhi cheezein hongi 🍀"
    )

    fun forToday(): String {
        val d = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        return daily[d % daily.size]
    }
}
