# Hatırlatıcı Not Defteri

Android için Türkçe not ve hatırlatma uygulaması. Konu başlığı, not metni, gün/ay/yıl ve saat seçimi sunar. Notlar cihazda yerel olarak saklanır; seçilen gelecek tarih/saat için Android alarm bildirimi kurulur.

## GitHub'da APK build
1. ZIP içeriğini GitHub deposuna yükleyin (dosya ve klasör yapısını koruyun).
2. `Actions` sekmesinde `Build APK` iş akışını çalıştırın veya `main` dalına push edin.
3. Tamamlanan workflow içindeki `HatirlaticiNotDefteri-debug-apk` artifact'ını indirin.
4. Artifact içindeki `app-debug.apk` dosyasını Android cihazınıza kurun.

Build: Java 17, Android SDK 34, Build Tools 34.0.0, NDK r26d istenen runner ortamıyla uyumludur. Bu temel uygulama native Java Android projesidir; NDK derleme adımı gerektirmez.

## Not
Android 13 ve üzeri sürümlerde bildirim izni istenir. Android'in kesin alarm izinleri ve pil tasarrufu ayarları bazı cihazlarda alarmın kesin zamanını etkileyebilir.
