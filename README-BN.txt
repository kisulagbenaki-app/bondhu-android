বন্ধু Android APK Starter Project

গুরুত্বপূর্ণ: এটি Android WebView APK-এর প্রাথমিক Build Project। তোমার আসল বন্ধু HTML এখনো এই কথোপকথনে পাওয়া যায়নি, তাই assets/index.html-এ placeholder রাখা হয়েছে। এটি দিয়ে এখনই তোমার আসল অ্যাপ তৈরি হয়েছে বলা যাবে না।

যা করতে হবে:
1) app/src/main/assets/index.html-এ তোমার সম্পূর্ণ আসল index.html বসাবে।
2) HTML-এর CSS/JS/ছবি/ফন্ট থাকলে সেগুলো একই relative path-সহ app/src/main/assets/ ফোল্ডারে রাখবে।
3) GitHub-এ পুরো bondhu-android ফোল্ডারের ভেতরের সব ফাইল Repository root-এ Upload করবে; bondhu-android নামে nested folder নয়।
4) GitHub Actions > Build Bondhu APK > Run workflow চালাবে।
5) Workflow শেষ হলে Artifacts থেকে Bondhu-debug-apk ডাউনলোড করবে।

App label: বন্ধু
Application ID: com.bondhu.superapp
Version: 1.0.0 (1)

নোট: প্রদত্ত PNG-টি বর্তমানে icon এবং drawable splash asset হিসেবে কপি করা হয়েছে। আলাদা vertical splash artwork এখনো তৈরি হয়নি। Release/Play Store signing, push notification, Firebase, location, file upload, phone/call intents বা background delivery integration এই starter-এ কনফিগার করা হয়নি। HTML-এর প্রয়োজন ও অনুমতি দেখে পরে যোগ করতে হবে।
