import 'dart:async';
import 'dart:convert';
import 'package:flutter/material.dart';
import 'package:flutter/services.dart';
import 'package:intl/intl.dart';
import 'package:shared_preferences/shared_preferences.dart';
import 'package:firebase_core/firebase_core.dart';
import 'package:cloud_firestore/cloud_firestore.dart';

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

// ------------------- থিম মডেল ও ডেটাবেস -------------------
class AppThemeData {
  final String name;
  final Color primary;
  final Color secondary;
  final Color accent;
  final Color cardBackground;
  final Color scaffoldBackground;
  final bool isDark;

  const AppThemeData({
    required this.name,
    required this.primary,
    required this.secondary,
    required this.accent,
    required this.cardBackground,
    required this.scaffoldBackground,
    this.isDark = false,
  });
}

final List<AppThemeData> appThemes = [
  const AppThemeData(
    name: "ক্লাসিক এমারেল্ড",
    primary: Color(0xFF0D5C3A),
    secondary: Color(0xFF1B8255),
    accent: Color(0xFFD4AF37),
    cardBackground: Colors.white,
    scaffoldBackground: Color(0xFFF4F7F5),
  ),
  const AppThemeData(
    name: "রয়েল সুবর্ণ (Gold)",
    primary: Color(0xFF8A6D1C),
    secondary: Color(0xFFB5933A),
    accent: Color(0xFFE5C158),
    cardBackground: Colors.white,
    scaffoldBackground: Color(0xFFFAF8F2),
  ),
  const AppThemeData(
    name: "মিডনাইট ওশেন (Dark)",
    primary: Color(0xFF0F2027),
    secondary: Color(0xFF203A43),
    accent: Color(0xFF2C5364),
    cardBackground: Color(0xFF1A262C),
    scaffoldBackground: Color(0xFF0D1418),
    isDark: true,
  ),
  const AppThemeData(
    name: "মদিনা গ্রিন",
    primary: Color(0xFF006C35),
    secondary: Color(0xFF009647),
    accent: Color(0xFFFFD700),
    cardBackground: Colors.white,
    scaffoldBackground: Color(0xFFF1F8F3),
  ),
  const AppThemeData(
    name: "রোজ ডন (Rose Dawn)",
    primary: Color(0xFF7A2048),
    secondary: Color(0xFF9E3160),
    accent: Color(0xFFE08BA8),
    cardBackground: Colors.white,
    scaffoldBackground: Color(0xFFFDF6F8),
  ),
  const AppThemeData(
    name: "পার্পল মিস্টিক",
    primary: Color(0xFF381460),
    secondary: Color(0xFF53228C),
    accent: Color(0xFFD4AF37),
    cardBackground: Colors.white,
    scaffoldBackground: Color(0xFFF7F4FA),
  ),
  const AppThemeData(
    name: "ডেজার্ট স্যান্ড",
    primary: Color(0xFF875836),
    secondary: Color(0xFFA67148),
    accent: Color(0xFFD99B66),
    cardBackground: Colors.white,
    scaffoldBackground: Color(0xFFF9F6F0),
  ),
  const AppThemeData(
    name: "টার্কিশ টিল",
    primary: Color(0xFF005F60),
    secondary: Color(0xFF008284),
    accent: Color(0xFF4DD0E1),
    cardBackground: Colors.white,
    scaffoldBackground: Color(0xFFEDF7F7),
  ),
  const AppThemeData(
    name: "ডার্ক ওনিক্স (Deep Dark)",
    primary: Color(0xFF1F1F1F),
    secondary: Color(0xFF333333),
    accent: Color(0xFF00E676),
    cardBackground: Color(0xFF242424),
    scaffoldBackground: Color(0xFF121212),
    isDark: true,
  ),
  const AppThemeData(
    name: "সানসেট অ্যাম্বার",
    primary: Color(0xFF9E4710),
    secondary: Color(0xFFBF5E1A),
    accent: Color(0xFFFFB300),
    cardBackground: Colors.white,
    scaffoldBackground: Color(0xFFFAF4F0),
  ),
];

ValueNotifier<int> activeThemeIndexNotifier = ValueNotifier<int>(0);

// ------------------- ফায়ারস্টোর সিঙ্ক সার্ভিস -------------------
class FirestoreSyncService {
  final FirebaseFirestore _firestore = FirebaseFirestore.instance;

  Future<void> backupUserData(String deviceId, Map<String, dynamic> data) async {
    await _firestore.collection('users').doc(deviceId).set(
      {
        ...data,
        'lastUpdated': FieldValue.serverTimestamp(),
      },
      SetOptions(merge: true),
    );
  }

  Future<Map<String, dynamic>?> restoreUserData(String deviceId) async {
    final DocumentSnapshot doc = await _firestore.collection('users').doc(deviceId).get();
    if (doc.exists && doc.data() != null) {
      return doc.data() as Map<String, dynamic>;
    }
    return null;
  }
}

// ------------------- অফলাইন পিডিএফ ডেটাবেস হ্যান্ডলার -------------------
class JsonPrayerDatabase {
  static Map<String, dynamic>? _db;

  static Future<void> loadDatabase() async {
    if (_db != null) return;
    try {
      final String jsonString = await rootBundle.loadString('assets/database.json');
      _db = json.decode(jsonString);
    } catch (e) {
      debugPrint("Database load error: $e");
    }
  }

  static List<String> getHeaders() {
    if (_db != null && _db!['headers'] != null) {
      return List<String>.from(_db!['headers']);
    }
    return [
      "তারিখ ইং",
      "সেহরী শেষ ফযর আরম্ভ",
      "ফযর শেষ",
      "ইশরাক আরম্ভ",
      "চাশত আরম্ভ",
      "জোয়াল আরম্ভ",
      "জোহর বা জুমা আরম্ভ",
      "আসর আরম্ভ",
      "আসর শেষ",
      "ইফতার বা মাগরিব আরম্ভ",
      "আওয়াবিন শেষ ইশা আরম্ভ",
      "মধ্যরাত্রি বা তাহাজ্জুদ আরম্ভ"
    ];
  }

  static Map<String, String> getScheduleForDate(DateTime date) {
    if (_db == null) return {};
    final String mKey = date.month.toString();
    final String dKey = date.day.toString();
    final monthData = _db!['months']?[mKey];
    if (monthData != null && monthData['days']?[dKey] != null) {
      final List times = monthData['days'][dKey];
      final headers = getHeaders();
      Map<String, String> schedule = {};
      for (int i = 0; i < times.length; i++) {
        schedule[headers[i + 1]] = times[i].toString();
      }
      return schedule;
    }
    return {};
  }
}

// ------------------- অ্যাপ রুট -------------------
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

// ------------------- মূল নেভিগেশন ও ড্রয়ার -------------------
class MainNavigationScreen extends StatefulWidget {
  const MainNavigationScreen({super.key});

  @override
  State<MainNavigationScreen> createState() => _MainNavigationScreenState();
}

class _MainNavigationScreenState extends State<MainNavigationScreen> {
  int _currentIndex = 0;
  bool _isLoading = true;

  final List<Widget> _screens = const [
    PrayerTimelineScreen(),
    TasbeehCounterScreen(),
    MonthlyTimetableScreen(),
  ];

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
            padding: const EdgeInsets.symmetric(horizontal: 16, vertical: 18),
            child: Column(
              mainAxisSize: MainAxisSize.min,
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Row(
                  mainAxisAlignment: MainAxisAlignment.spaceBetween,
                  children: [
                    Text(
                      "১০টি বিশেষ থিম পছন্দ করুন",
                      style: TextStyle(
                        fontSize: 18,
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
                const SizedBox(height: 12),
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
              padding: const EdgeInsets.only(top: 50, bottom: 24, left: 20, right: 20),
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
                    radius: 30,
                    backgroundColor: currentTheme.accent.withOpacity(0.2),
                    child: Icon(Icons.mosque_rounded, size: 36, color: currentTheme.accent),
                  ),
                  const SizedBox(height: 14),
                  const Text(
                    "নামাজের ওয়াক্ত",
                    style: TextStyle(color: Colors.white, fontSize: 20, fontWeight: FontWeight.bold),
                  ),
                  const SizedBox(height: 4),
                  Text(
                    "অফলাইন বার্ষিক ক্যালেন্ডার",
                    style: TextStyle(color: Colors.white.withOpacity(0.8), fontSize: 13),
                  ),
                ],
              ),
            ),
            const SizedBox(height: 12),
            ListTile(
              leading: Icon(Icons.palette_outlined, color: currentTheme.primary),
              title: const Text("থিম পরিবর্তন করুন (১০টি অপশন)", style: TextStyle(fontWeight: FontWeight.w600)),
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
      body: _screens[_currentIndex],
      bottomNavigationBar: NavigationBar(
        selectedIndex: _currentIndex,
        onDestinationSelected: (idx) => setState(() => _currentIndex = idx),
        destinations: const [
          NavigationDestination(
            icon: Icon(Icons.access_time_rounded),
            selectedIcon: Icon(Icons.access_time_filled_rounded),
            label: 'ওয়াক্ত',
          ),
          NavigationDestination(
            icon: Icon(Icons.touch_app_outlined),
            selectedIcon: Icon(Icons.touch_app_rounded),
            label: 'তাসবীহ',
          ),
          NavigationDestination(
            icon: Icon(Icons.calendar_month_outlined),
            selectedIcon: Icon(Icons.calendar_month_rounded),
            label: 'ক্যালেন্ডার',
          ),
        ],
      ),
    );
  }
}

// ------------------- প্রিমিয়াম মেইন স্ক্রিন -------------------
class PrayerTimelineScreen extends StatefulWidget {
  const PrayerTimelineScreen({super.key});

  @override
  State<PrayerTimelineScreen> createState() => _PrayerTimelineScreenState();
}

class _PrayerTimelineScreenState extends State<PrayerTimelineScreen> {
  late Timer _timer;
  DateTime _now = DateTime.now();
  final FirestoreSyncService _syncService = FirestoreSyncService();

  @override
  void initState() {
    super.initState();
    _timer = Timer.periodic(const Duration(seconds: 1), (_) {
      if (mounted) setState(() => _now = DateTime.now());
    });
  }

  @override
  void dispose() {
    _timer.cancel();
    super.dispose();
  }

  String _toBengaliNumeral(String input) {
    const en = ['0', '1', '2', '3', '4', '5', '6', '7', '8', '9'];
    const bn = ['০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯'];
    for (int i = 0; i < en.length; i++) {
      input = input.replaceAll(en[i], bn[i]);
    }
    return input;
  }

  Future<void> _triggerBackup() async {
    try {
      final prefs = await SharedPreferences.getInstance();
      int tasbeeh = prefs.getInt('tasbeeh_count') ?? 0;
      await _syncService.backupUserData('device_default_user', {
        'tasbeehCount': tasbeeh,
        'syncedAt': _now.toIso8601String(),
      });
      if (mounted) {
        ScaffoldMessenger.of(context).showSnackBar(
          const SnackBar(content: Text('ক্লাউডে ব্যাকআপ সফল হয়েছে!')),
        );
      }
    } catch (e) {
      if (mounted) {
        ScaffoldMessenger.of(context).showSnackBar(
          SnackBar(content: Text('ব্যাকআপ ব্যর্থ হয়েছে: $e')),
        );
      }
    }
  }

  IconData _getIconForWaqt(String name) {
    if (name.contains("সেহরী") || name.contains("ফযর")) return Icons.wb_twilight_rounded;
    if (name.contains("ইশরাক") || name.contains("চাশত")) return Icons.wb_sunny_outlined;
    if (name.contains("জোয়াল") || name.contains("জোহর")) return Icons.wb_sunny_rounded;
    if (name.contains("আসর")) return Icons.brightness_medium_rounded;
    if (name.contains("ইফতার") || name.contains("মাগরিব")) return Icons.bedtime_outlined;
    if (name.contains("ইশা")) return Icons.nightlight_round;
    return Icons.star_border_rounded;
  }

  @override
  Widget build(BuildContext context) {
    final currentTheme = appThemes[activeThemeIndexNotifier.value];
    final schedule = JsonPrayerDatabase.getScheduleForDate(_now);
    final headers = JsonPrayerDatabase.getHeaders();
    final monthNames = [
      '', 'জানুয়ারী', 'ফেব্রুয়ারী', 'মার্চ', 'এপ্রিল', 'মে', 'জুন',
      'জুলাই', 'আগষ্ট', 'সেপ্টেম্বর', 'অক্টোবর', 'নভেম্বর', 'ডিসেম্বর'
    ];

    final dateString =
        "${_toBengaliNumeral(_now.day.toString())} ${monthNames[_now.month]} ${_toBengaliNumeral(_now.year.toString())}";
    final timeString = DateFormat('hh:mm:ss a').format(_now);

    return Scaffold(
      appBar: AppBar(
        title: const Text('নামাজের ওয়াক্ত', style: TextStyle(fontWeight: FontWeight.bold)),
        centerTitle: true,
        actions: [
          IconButton(
            icon: const Icon(Icons.cloud_upload_outlined),
            tooltip: 'ক্লাউড ব্যাকআপ',
            onPressed: _triggerBackup,
          ),
        ],
      ),
      body: SafeArea(
        child: Padding(
          padding: const EdgeInsets.symmetric(horizontal: 16.0, vertical: 8.0),
          child: Column(
            children: [
              // ডায়নামিক প্রিমিয়াম হেডার কার্ড
              Container(
                width: double.infinity,
                padding: const EdgeInsets.all(22),
                decoration: BoxDecoration(
                  gradient: LinearGradient(
                    colors: [currentTheme.primary, currentTheme.secondary],
                    begin: Alignment.topLeft,
                    end: Alignment.bottomRight,
                  ),
                  borderRadius: BorderRadius.circular(24),
                  boxShadow: [
                    BoxShadow(
                      color: currentTheme.primary.withOpacity(0.35),
                      blurRadius: 18,
                      offset: const Offset(0, 8),
                    )
                  ],
                ),
                child: Column(
                  children: [
                    Row(
                      mainAxisAlignment: MainAxisAlignment.spaceBetween,
                      children: [
                        Row(
                          children: [
                            Icon(Icons.calendar_today_rounded, size: 16, color: currentTheme.accent),
                            const SizedBox(width: 8),
                            Text(
                              dateString,
                              style: TextStyle(
                                color: currentTheme.accent,
                                fontSize: 16,
                                fontWeight: FontWeight.bold,
                              ),
                            ),
                          ],
                        ),
                        Container(
                          padding: const EdgeInsets.symmetric(horizontal: 10, vertical: 4),
                          decoration: BoxDecoration(
                            color: Colors.white.withOpacity(0.18),
                            borderRadius: BorderRadius.circular(12),
                          ),
                          child: const Text(
                            "অফলাইন ক্যালেন্ডার",
                            style: TextStyle(color: Colors.white, fontSize: 11, fontWeight: FontWeight.bold),
                          ),
                        ),
                      ],
                    ),
                    const SizedBox(height: 18),
                    Row(
                      mainAxisAlignment: MainAxisAlignment.center,
                      children: [
                        Icon(Icons.access_time_filled, color: Colors.white.withOpacity(0.9), size: 28),
                        const SizedBox(width: 10),
                        Text(
                          _toBengaliNumeral(timeString),
                          style: const TextStyle(
                            color: Colors.white,
                            fontSize: 26,
                            fontWeight: FontWeight.w900,
                            letterSpacing: 1.5,
                          ),
                        ),
                      ],
                    ),
                    const SizedBox(height: 8),
                    Text(
                      "বার্ষিক স্থায়ী নামাজের সময়সূচী",
                      style: TextStyle(color: Colors.white.withOpacity(0.85), fontSize: 13),
                    ),
                  ],
                ),
              ),
              const SizedBox(height: 16),
              // সময়তালিকা তালিকা
              Expanded(
                child: ListView.separated(
                  itemCount: headers.length - 1,
                  separatorBuilder: (_, __) => const SizedBox(height: 10),
                  itemBuilder: (context, index) {
                    final headerName = headers[index + 1];
                    final time = schedule[headerName] ?? '--';

                    return Container(
                      decoration: BoxDecoration(
                        color: currentTheme.cardBackground,
                        borderRadius: BorderRadius.circular(16),
                        border: Border.all(
                          color: currentTheme.primary.withOpacity(0.15),
                          width: 1,
                        ),
                        boxShadow: [
                          BoxShadow(
                            color: Colors.black.withOpacity(currentTheme.isDark ? 0.2 : 0.03),
                            blurRadius: 10,
                            offset: const Offset(0, 3),
                          )
                        ],
                      ),
                      child: ListTile(
                        contentPadding: const EdgeInsets.symmetric(horizontal: 16, vertical: 2),
                        leading: Container(
                          width: 42,
                          height: 42,
                          decoration: BoxDecoration(
                            color: currentTheme.primary.withOpacity(0.1),
                            borderRadius: BorderRadius.circular(12),
                          ),
                          child: Icon(
                            _getIconForWaqt(headerName),
                            color: currentTheme.primary,
                            size: 22,
                          ),
                        ),
                        title: Text(
                          headerName,
                          style: TextStyle(
                            fontWeight: FontWeight.w700,
                            fontSize: 14.5,
                            color: currentTheme.isDark ? Colors.white : Colors.black87,
                          ),
                        ),
                        trailing: Container(
                          padding: const EdgeInsets.symmetric(horizontal: 14, vertical: 6),
                          decoration: BoxDecoration(
                            color: currentTheme.primary.withOpacity(0.08),
                            borderRadius: BorderRadius.circular(10),
                          ),
                          child: Text(
                            _toBengaliNumeral(time),
                            style: TextStyle(
                              fontSize: 16.5,
                              fontWeight: FontWeight.w800,
                              color: currentTheme.primary,
                            ),
                          ),
                        ),
                      ),
                    );
                  },
                ),
              ),
            ],
          ),
        ),
      ),
    );
  }
}

// ------------------- ডিজিটাল তাসবীহ স্ক্রিন -------------------
class TasbeehCounterScreen extends StatefulWidget {
  const TasbeehCounterScreen({super.key});

  @override
  State<TasbeehCounterScreen> createState() => _TasbeehCounterScreenState();
}

class _TasbeehCounterScreenState extends State<TasbeehCounterScreen> {
  int _counter = 0;
  final FirestoreSyncService _syncService = FirestoreSyncService();

  @override
  void initState() {
    super.initState();
    _loadCounter();
  }

  Future<void> _loadCounter() async {
    final prefs = await SharedPreferences.getInstance();
    setState(() => _counter = prefs.getInt('tasbeeh_count') ?? 0);
  }

  Future<void> _incrementCounter() async {
    final prefs = await SharedPreferences.getInstance();
    setState(() => _counter++);
    await prefs.setInt('tasbeeh_count', _counter);
  }

  Future<void> _resetCounter() async {
    final prefs = await SharedPreferences.getInstance();
    setState(() => _counter = 0);
    await prefs.setInt('tasbeeh_count', 0);
  }

  Future<void> _restoreFromCloud() async {
    try {
      final data = await _syncService.restoreUserData('device_default_user');
      if (data != null && data.containsKey('tasbeehCount')) {
        setState(() => _counter = data['tasbeehCount'] as int);
        final prefs = await SharedPreferences.getInstance();
        await prefs.setInt('tasbeeh_count', _counter);
        if (mounted) {
          ScaffoldMessenger.of(context).showSnackBar(
            const SnackBar(content: Text('তাসবীহ ডেটা রিস্টোর সম্পন্ন হয়েছে!')),
          );
        }
      } else {
        if (mounted) {
          ScaffoldMessenger.of(context).showSnackBar(
            const SnackBar(content: Text('ক্লাউডে কোনো ব্যাকআপ নেই।')),
          );
        }
      }
    } catch (e) {
      if (mounted) {
        ScaffoldMessenger.of(context).showSnackBar(
          SnackBar(content: Text('রিস্টোর সমস্যা: $e')),
        );
      }
    }
  }

  String _toBengaliNumeral(String input) {
    const en = ['0', '1', '2', '3', '4', '5', '6', '7', '8', '9'];
    const bn = ['০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯'];
    for (int i = 0; i < en.length; i++) {
      input = input.replaceAll(en[i], bn[i]);
    }
    return input;
  }

  @override
  Widget build(BuildContext context) {
    final currentTheme = appThemes[activeThemeIndexNotifier.value];

    return Scaffold(
      appBar: AppBar(
        title: const Text('ডিজিটাল তাসবীহ', style: TextStyle(fontWeight: FontWeight.bold)),
        centerTitle: true,
        actions: [
          IconButton(
            icon: const Icon(Icons.cloud_download_outlined),
            tooltip: 'ক্লাউড থেকে রিস্টোর',
            onPressed: _restoreFromCloud,
          ),
          IconButton(
            icon: const Icon(Icons.refresh_rounded),
            tooltip: 'রিসেট',
            onPressed: _resetCounter,
          ),
        ],
      ),
      body: Center(
        child: Column(
          mainAxisAlignment: MainAxisAlignment.center,
          children: [
            Container(
              padding: const EdgeInsets.symmetric(horizontal: 24, vertical: 10),
              decoration: BoxDecoration(
                color: currentTheme.primary.withOpacity(0.12),
                borderRadius: BorderRadius.circular(20),
                border: Border.all(color: currentTheme.primary.withOpacity(0.3)),
              ),
              child: Text(
                'সুবহানাল্লাহ • আলহামদুলিল্লাহ • আল্লাহু আকবার',
                style: TextStyle(
                  color: currentTheme.primary,
                  fontWeight: FontWeight.bold,
                  fontSize: 14.5,
                ),
              ),
            ),
            const SizedBox(height: 52),
            GestureDetector(
              onTap: _incrementCounter,
              child: Container(
                width: 220,
                height: 220,
                decoration: BoxDecoration(
                  shape: BoxShape.circle,
                  gradient: LinearGradient(
                    colors: [currentTheme.primary, currentTheme.secondary],
                    begin: Alignment.topLeft,
                    end: Alignment.bottomRight,
                  ),
                  boxShadow: [
                    BoxShadow(
                      color: currentTheme.primary.withOpacity(0.4),
                      blurRadius: 30,
                      offset: const Offset(0, 10),
                    ),
                  ],
                  border: Border.all(color: currentTheme.accent, width: 4),
                ),
                child: Center(
                  child: Text(
                    _toBengaliNumeral('$_counter'),
                    style: const TextStyle(
                      color: Colors.white,
                      fontSize: 54,
                      fontWeight: FontWeight.bold,
                    ),
                  ),
                ),
              ),
            ),
            const SizedBox(height: 36),
            Text(
              "গণনা করতে বৃত্তে স্পর্শ করুন",
              style: TextStyle(
                color: currentTheme.isDark ? Colors.white60 : Colors.black54,
                fontSize: 14,
              ),
            ),
          ],
        ),
      ),
    );
  }
}

// ------------------- মাসিক ক্যালেন্ডার স্ক্রিন -------------------
class MonthlyTimetableScreen extends StatelessWidget {
  const MonthlyTimetableScreen({super.key});

  String _toBengaliNumeral(String input) {
    const en = ['0', '1', '2', '3', '4', '5', '6', '7', '8', '9'];
    const bn = ['০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯'];
    for (int i = 0; i < en.length; i++) {
      input = input.replaceAll(en[i], bn[i]);
    }
    return input;
  }

  @override
  Widget build(BuildContext context) {
    final currentTheme = appThemes[activeThemeIndexNotifier.value];
    final now = DateTime.now();
    final daysInMonth = DateUtils.getDaysInMonth(now.year, now.month);
    final monthNames = [
      '', 'জানুয়ারী', 'ফেব্রুয়ারী', 'মার্চ', 'এপ্রিল', 'মে', 'জুন',
      'জুলাই', 'আগষ্ট', 'সেপ্টেম্বর', 'অক্টোবর', 'নভেম্বর', 'ডিসেম্বর'
    ];

    return Scaffold(
      appBar: AppBar(
        title: Text('${monthNames[now.month]} ক্যালেন্ডার', style: const TextStyle(fontWeight: FontWeight.bold)),
        centerTitle: true,
      ),
      body: ListView.builder(
        padding: const EdgeInsets.all(12),
        itemCount: daysInMonth,
        itemBuilder: (context, index) {
          final dayDate = DateTime(now.year, now.month, index + 1);
          final s = JsonPrayerDatabase.getScheduleForDate(dayDate);
          final bool isToday = dayDate.day == now.day;

          return Card(
            elevation: isToday ? 2.5 : 0.5,
            color: isToday ? currentTheme.primary.withOpacity(0.12) : currentTheme.cardBackground,
            margin: const EdgeInsets.only(bottom: 8),
            shape: RoundedRectangleBorder(
              borderRadius: BorderRadius.circular(14),
              side: BorderSide(
                color: isToday ? currentTheme.primary : Colors.black12,
                width: isToday ? 1.5 : 0.6,
              ),
            ),
            child: Padding(
              padding: const EdgeInsets.symmetric(horizontal: 14, vertical: 12),
              child: Row(
                mainAxisAlignment: MainAxisAlignment.spaceBetween,
                children: [
                  Text(
                    '${_toBengaliNumeral((index + 1).toString().padLeft(2, '0'))} ${monthNames[now.month]}',
                    style: TextStyle(
                      fontWeight: FontWeight.bold,
                      color: isToday ? currentTheme.primary : (currentTheme.isDark ? Colors.white : Colors.black87),
                    ),
                  ),
                  Text('ফজর: ${_toBengaliNumeral(s["সেহরী শেষ ফযর আরম্ভ"] ?? "")}'),
                  Text('জোহর: ${_toBengaliNumeral(s["জোহর বা জুমা আরম্ভ"] ?? "")}'),
                  Text('মাগরিব: ${_toBengaliNumeral(s["ইফতার বা মাগরিব আরম্ভ"] ?? "")}'),
                ],
              ),
            ),
          );
        },
      ),
    );
  }
}
