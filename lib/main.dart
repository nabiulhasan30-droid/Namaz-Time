import 'package:flutter/material.dart';
import 'package:shared_preferences/shared_preferences.dart';
import 'package:firebase_core/firebase_core.dart';
import 'models/app_theme.dart';
import 'services/prayer_database.dart';
import 'screens/main_screen.dart';

void main() async {
  WidgetsFlutterBinding.ensureInitialized();
  await Firebase.initializeApp(
    options: const FirebaseOptions(
      apiKey: "AIzaSyDummyKeyForProductionCIBuildOnly000",
      appId: "1:1234567890:android:abcdef1234567890",
      messagingSenderId: "1234567890",
      projectId: "noortime-app",
    ),
  );
  runApp(const NoorTimeApp());
}

class NoorTimeApp extends StatefulWidget {
  const NoorTimeApp({super.key});

  @override
  State<NoorTimeApp> createState() => _NoorTimeAppState();
}

class _NoorTimeAppState extends State<NoorTimeApp> {
  @override
  void initState() {
    super.initState();
    _loadSavedTheme();
  }

  Future<void> _loadSavedTheme() async {
    final prefs = await SharedPreferences.getInstance();
    activeThemeIndexNotifier.value = prefs.getInt('selected_theme_idx') ?? 0;
  }

  @override
  Widget build(BuildContext context) {
    return ValueListenableBuilder<int>(
      valueListenable: activeThemeIndexNotifier,
      builder: (context, currentThemeIdx, child) {
        final currentTheme = appThemes[currentThemeIdx];

        return MaterialApp(
          title: 'নামাজের ওয়াক্ত',
          debugShowCheckedModeBanner: false,
          theme: ThemeData(
            useMaterial3: true,
            brightness: currentTheme.isDark ? Brightness.dark : Brightness.light,
            scaffoldBackgroundColor: currentTheme.scaffoldBackground,
            colorScheme: ColorScheme.fromSeed(
              seedColor: currentTheme.primary,
              brightness: currentTheme.isDark ? Brightness.dark : Brightness.light,
              primary: currentTheme.primary,
              secondary: currentTheme.secondary,
              surface: currentTheme.cardBackground,
            ),
          ),
          home: const MainNavigationScreen(),
        );
      },
    );
  }
}

class MainNavigationScreen extends StatefulWidget {
  const MainNavigationScreen({super.key});

  @override
  State<MainNavigationScreen> createState() => _MainNavigationScreenState();
}

class _MainNavigationScreenState extends State<MainNavigationScreen> {
  int _currentIndex = 0;
  bool _isLoading = true;

  @override
  void initState() {
    super.initState();
    _initDb();
  }

  Future<void> _initDb() async {
    await JsonPrayerDatabase.loadDatabase();
    if (mounted) setState(() => _isLoading = false);
  }

  void _showThemeSelector() {
    final currentTheme = appThemes[activeThemeIndexNotifier.value];
    showModalBottomSheet(
      context: context,
      backgroundColor: currentTheme.cardBackground,
      shape: const RoundedRectangleBorder(
        borderRadius: BorderRadius.vertical(top: Radius.circular(24)),
      ),
      builder: (context) {
        return SafeArea(
          child: Padding(
            padding: const EdgeInsets.symmetric(horizontal: 16, vertical: 16),
            child: Column(
              mainAxisSize: MainAxisSize.min,
              children: [
                Row(
                  mainAxisAlignment: MainAxisAlignment.spaceBetween,
                  children: [
                    Text(
                      "১০টি বিশেষ থিম পছন্দ করুন",
                      style: TextStyle(
                        fontSize: 17,
                        fontWeight: FontWeight.bold,
                        color: currentTheme.isDark ? Colors.white : Colors.black87,
                      ),
                    ),
                    IconButton(
                      icon: const Icon(Icons.close),
                      onPressed: () => Navigator.pop(context),
                    )
                  ],
                ),
                const SizedBox(height: 8),
                Expanded(
                  child: ListView.separated(
                    itemCount: appThemes.length,
                    separatorBuilder: (_, __) => const SizedBox(height: 8),
                    itemBuilder: (context, idx) {
                      final item = appThemes[idx];
                      final isSelected = activeThemeIndexNotifier.value == idx;

                      return ListTile(
                        shape: RoundedRectangleBorder(
                          borderRadius: BorderRadius.circular(14),
                          side: BorderSide(
                            color: isSelected ? item.primary : Colors.black12,
                            width: isSelected ? 2 : 1,
                          ),
                        ),
                        tileColor: isSelected ? item.primary.withOpacity(0.08) : Colors.transparent,
                        leading: Container(
                          width: 30,
                          height: 30,
                          decoration: BoxDecoration(
                            gradient: LinearGradient(colors: [item.primary, item.secondary]),
                            shape: BoxShape.circle,
                            border: Border.all(color: item.accent, width: 2),
                          ),
                        ),
                        title: Text(
                          item.name,
                          style: TextStyle(
                            fontWeight: isSelected ? FontWeight.bold : FontWeight.w600,
                            color: isSelected ? item.primary : (currentTheme.isDark ? Colors.white : Colors.black87),
                          ),
                        ),
                        trailing: isSelected
                            ? Icon(Icons.check_circle_rounded, color: item.primary)
                            : null,
                        onTap: () async {
                          activeThemeIndexNotifier.value = idx;
                          final prefs = await SharedPreferences.getInstance();
                          await prefs.setInt('selected_theme_idx', idx);
                          if (context.mounted) Navigator.pop(context);
                        },
                      );
                    },
                  ),
                ),
              ],
            ),
          ),
        );
      },
    );
  }

  @override
  Widget build(BuildContext context) {
    if (_isLoading) {
      return const Scaffold(
        body: Center(child: CircularProgressIndicator(color: Color(0xFF0D5C3A))),
      );
    }

    final currentTheme = appThemes[activeThemeIndexNotifier.value];

    return Scaffold(
      drawer: Drawer(
        backgroundColor: currentTheme.scaffoldBackground,
        child: Column(
          children: [
            Container(
              width: double.infinity,
              padding: const EdgeInsets.only(top: 50, bottom: 20, left: 20, right: 20),
              decoration: BoxDecoration(
                gradient: LinearGradient(
                  colors: [currentTheme.primary, currentTheme.secondary],
                  begin: Alignment.topLeft,
                  end: Alignment.bottomRight,
                ),
              ),
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  CircleAvatar(
                    radius: 28,
                    backgroundColor: currentTheme.accent.withOpacity(0.2),
                    child: Icon(Icons.mosque_rounded, size: 32, color: currentTheme.accent),
                  ),
                  const SizedBox(height: 12),
                  const Text(
                    "নামাজের ওয়াক্ত",
                    style: TextStyle(color: Colors.white, fontSize: 19, fontWeight: FontWeight.bold),
                  ),
                  const SizedBox(height: 2),
                  Text(
                    "অফলাইন বার্ষিক ক্যালেন্ডার",
                    style: TextStyle(color: Colors.white.withOpacity(0.8), fontSize: 12.5),
                  ),
                ],
              ),
            ),
            const SizedBox(height: 10),
            ListTile(
              leading: Icon(Icons.palette_outlined, color: currentTheme.primary),
              title: const Text("থিম পরিবর্তন করুন (১০টি থিম)", style: TextStyle(fontWeight: FontWeight.w600)),
              trailing: Container(
                padding: const EdgeInsets.symmetric(horizontal: 8, vertical: 4),
                decoration: BoxDecoration(
                  color: currentTheme.primary.withOpacity(0.1),
                  borderRadius: BorderRadius.circular(10),
                ),
                child: Text(
                  currentTheme.name,
                  style: TextStyle(fontSize: 11, color: currentTheme.primary, fontWeight: FontWeight.bold),
                ),
              ),
              onTap: () {
                Navigator.pop(context);
                _showThemeSelector();
              },
            ),
            const Divider(indent: 16, endIndent: 16),
            ListTile(
              leading: Icon(Icons.info_outline_rounded, color: currentTheme.primary),
              title: const Text("তথ্যসূত্র ও কম্পাইলার", style: TextStyle(fontWeight: FontWeight.w600)),
              subtitle: const Text("মহঃ মনোয়ার রহমান • ৭৮৭২১১৫৮৮৭"),
            ),
          ],
        ),
      ),
      body: const MainPrayerScreen(),
    );
  }
}
