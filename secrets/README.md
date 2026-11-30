PASSWORD SECTION
1) `password.example.txt` ko copy karke `password.txt` banao, usme apna password (sirf 1 line) likho.
2) GitHub par build ke liye (best): Repo -> Settings -> Secrets and variables -> Actions -> New secret -> Name: APP_PASSWORD, Value: tumhara password.
   (password.txt gitignored hai, GitHub par nahi jayegi.)
3) APK me plain password nahi, sirf hash jata hai.
