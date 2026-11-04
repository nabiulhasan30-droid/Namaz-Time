import 'package:flutter/material.dart';
import 'package:shared_preferences/shared_preferences.dart';
import 'package:firebase_core/firebase_core.dart';
import 'models/app_theme.dart';
import 'services/prayer_database.dart';
import 'screens/main_screen.dart';
import 'screens/tasbeeh_screen.dart';
import 'screens/qibla_screen.dart';
import 'screens/alarm_screen.dart';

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
          title: 'NamazTime',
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
  bool _isLoading = true;
  final GlobalKey<ScaffoldState> _scaffoldKey = GlobalKey<ScaffoldState>();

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
      isScrollControlled: true,
      shape: const RoundedRectangleBorder(
        borderRadius: BorderRadius.vertical(top: Radius.circular(24)),
      ),
      builder: (context) {
        return SafeArea(
          child: Container(
            height: MediaQuery.of(context).size.height * 0.7,
            padding: const EdgeInsets.symmetric(horizontal: 16, vertical: 16),
            child: Column(
              children: [
                Row(
                  mainAxisAlignment: MainAxisAlignment.spaceBetween,
                  children: [
                    Text(
                      "১০টি আকর্ষণীয় প্রিমিয়াম থিম",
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
                            color: isSelected ? item.accent : Colors.black12,
                            width: isSelected ? 2.2 : 1,
                          ),
                        ),
                        tileColor: isSelected ? item.primary.withOpacity(0.15) : Colors.transparent,
                        leading: Container(
                          width: 32,
                          height: 32,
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
                            color: isSelected ? item.accent : (currentTheme.isDark ? Colors.white : Colors.black87),
                          ),
                        ),
                        trailing: isSelected
                            ? Icon(Icons.check_circle_rounded, color: item.accent)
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

  void _showAboutDeveloper() {
    final currentTheme = appThemes[activeThemeIndexNotifier.value];
    showDialog(
      context: context,
      builder: (context) {
        return Dialog(
          backgroundColor: currentTheme.cardBackground,
          shape: RoundedRectangleBorder(
            borderRadius: BorderRadius.circular(24),
            side: BorderSide(color: currentTheme.accent, width: 1.5),
          ),
          child: SingleChildScrollView(
            padding: const EdgeInsets.all(20),
            child: Column(
              mainAxisSize: MainAxisSize.min,
              children: [
                Container(
                  padding: const EdgeInsets.all(3),
                  decoration: BoxDecoration(
                    shape: BoxShape.circle,
                    border: Border.all(color: currentTheme.accent, width: 2.5),
                    boxShadow: [
                      BoxShadow(color: currentTheme.accent.withOpacity(0.3), blurRadius: 10)
                    ],
                  ),
                  child: ClipOval(
                    child: Image.asset(
                      'assets/profile.png',
                      width: 90,
                      height: 90,
                      fit: BoxFit.cover,
                      errorBuilder: (context, error, stackTrace) {
                        return CircleAvatar(
                          radius: 45,
                          backgroundColor: currentTheme.primary,
                          child: const Icon(Icons.person, size: 50, color: Colors.white),
                        );
                      },
                    ),
                  ),
                ),
                const SizedBox(height: 14),
                Text(
                  "Nabiul Hasan (নাবিউল হাসান)",
                  textAlign: TextAlign.center,
                  style: TextStyle(
                    fontSize: 18,
                    fontWeight: FontWeight.bold,
                    color: currentTheme.isDark ? Colors.white : currentTheme.primary,
                  ),
                ),
                const SizedBox(height: 2),
                Text(
                  "Senior Software Developer & Educator",
                  style: TextStyle(
                    fontSize: 12,
                    fontWeight: FontWeight.w600,
                    color: currentTheme.accent,
                  ),
                ),
                const SizedBox(height: 12),
                const Divider(),
                const SizedBox(height: 8),
                Align(
                  alignment: Alignment.centerLeft,
                  child: Text(
                    "Academic & Technical Credentials:",
                    style: TextStyle(
                      fontSize: 12.5,
                      fontWeight: FontWeight.bold,
                      color: currentTheme.isDark ? Colors.white70 : Colors.black87,
                    ),
                  ),
                ),
                const SizedBox(height: 6),
                _buildInfoBadge("M.A. & B.A. in English", currentTheme),
                _buildInfoBadge("M.A. & B.A. in Arabic", currentTheme),
                _buildInfoBadge("Bachelor of Education (B.Ed.)", currentTheme),
                _buildInfoBadge("Diploma in Pharmacy (D.Pharm)", currentTheme),
                _buildInfoBadge("Advance Computer Software Diplomas", currentTheme),
                const SizedBox(height: 12),
                Container(
                  padding: const EdgeInsets.symmetric(horizontal: 12, vertical: 8),
                  decoration: BoxDecoration(
                    color: currentTheme.primary.withOpacity(0.1),
                    borderRadius: BorderRadius.circular(12),
                    border: Border.all(color: currentTheme.primary.withOpacity(0.2)),
                  ),
                  child: Row(
                    mainAxisAlignment: MainAxisAlignment.center,
                    children: [
                      Icon(Icons.phone, size: 15, color: currentTheme.primary),
                      const SizedBox(width: 8),
                      Text(
                        "+91 9874818757",
                        style: TextStyle(
                          fontSize: 13,
                          fontWeight: FontWeight.bold,
                          color: currentTheme.primary,
                        ),
                      ),
                    ],
                  ),
                ),
                const SizedBox(height: 14),
                ElevatedButton(
                  style: ElevatedButton.styleFrom(
                    backgroundColor: currentTheme.primary,
                    shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(12)),
                  ),
                  onPressed: () => Navigator.pop(context),
                  child: const Text("বন্ধ করুন", style: TextStyle(color: Colors.white)),
                ),
              ],
            ),
          ),
        );
      },
    );
  }

  Widget _buildInfoBadge(String text, AppThemeData theme) {
    return Padding(
      padding: const EdgeInsets.only(bottom: 4.0),
      child: Row(
        children: [
          Icon(Icons.check_circle_outline, size: 14, color: theme.accent),
          const SizedBox(width: 6),
          Expanded(
            child: Text(
              text,
              style: TextStyle(
                fontSize: 11.5,
                color: theme.isDark ? Colors.white70 : Colors.black87,
              ),
            ),
          ),
        ],
      ),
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
      key: _scaffoldKey,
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
              leading: Icon(Icons.notifications_active_rounded, color: currentTheme.accent),
              title: const Text("আজান ও অ্যালার্ম", style: TextStyle(fontWeight: FontWeight.w600)),
              subtitle: const Text("ওয়াক্ত মতো নোটিফিকেশন সেটিংস", style: TextStyle(fontSize: 11)),
              onTap: () {
                Navigator.pop(context);
                Navigator.push(context, MaterialPageRoute(builder: (c) => const AzanAlarmScreen()));
              },
            ),
            ListTile(
              leading: Icon(Icons.explore_rounded, color: const Color(0xFF10B981)),
              title: const Text("ক্বিবলা কম্পাস", style: TextStyle(fontWeight: FontWeight.w600)),
              subtitle: const Text("সঠিক ক্বিবলা দিক নির্ণয়", style: TextStyle(fontSize: 11)),
              onTap: () {
                Navigator.pop(context);
                Navigator.push(context, MaterialPageRoute(builder: (c) => const QiblaScreen()));
              },
            ),
            ListTile(
              leading: Icon(Icons.fingerprint_rounded, color: const Color(0xFF38BDF8)),
              title: const Text("ডিজিটাল তসবিহ", style: TextStyle(fontWeight: FontWeight.w600)),
              subtitle: const Text("দৈনিক জিকর ও দোয়া কাউন্টার", style: TextStyle(fontSize: 11)),
              onTap: () {
                Navigator.pop(context);
                Navigator.push(context, MaterialPageRoute(builder: (c) => const TasbeehScreen()));
              },
            ),
            const Divider(indent: 16, endIndent: 16),
            ListTile(
              leading: Icon(Icons.palette_outlined, color: currentTheme.accent),
              title: const Text("থিমস (Themes)", style: TextStyle(fontWeight: FontWeight.w600)),
              trailing: Container(
                padding: const EdgeInsets.symmetric(horizontal: 8, vertical: 4),
                decoration: BoxDecoration(
                  color: currentTheme.primary.withOpacity(0.12),
                  borderRadius: BorderRadius.circular(10),
                  border: Border.all(color: currentTheme.accent.withOpacity(0.5)),
                ),
                child: Text(
                  currentTheme.name.split('.').last.trim(),
                  style: TextStyle(fontSize: 10.5, color: currentTheme.accent, fontWeight: FontWeight.bold),
                ),
              ),
              onTap: () {
                Navigator.pop(context);
                _showThemeSelector();
              },
            ),
            const Divider(indent: 16, endIndent: 16),
            ListTile(
              leading: Icon(Icons.person_pin_rounded, color: currentTheme.accent),
              title: const Text("About Developer", style: TextStyle(fontWeight: FontWeight.w600)),
              subtitle: const Text("নাবিউল হাসান (Nabiul Hasan)"),
              onTap: () {
                Navigator.pop(context);
                _showAboutDeveloper();
              },
            ),
          ],
        ),
      ),
      body: MainPrayerScreen(scaffoldKey: _scaffoldKey),
    );
  }
}
