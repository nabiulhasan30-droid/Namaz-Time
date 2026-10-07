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

class NoorTimeApp extends StatelessWidget {
  const NoorTimeApp({super.key});

  @override
  Widget build(BuildContext context) {
    const Color emeraldPrimary = Color(0xFF0D5C3A);
    const Color warmGold = Color(0xFFD4AF37);
    const Color darkOnyx = Color(0xFF101815);

    return MaterialApp(
      title: 'NoorTime',
      debugShowCheckedModeBanner: false,
      themeMode: ThemeMode.system,
      theme: ThemeData(
        useMaterial3: true,
        brightness: Brightness.light,
        scaffoldBackgroundColor: const Color(0xFFF7FAF8),
        colorScheme: ColorScheme.fromSeed(
          seedColor: emeraldPrimary,
          primary: emeraldPrimary,
          secondary: warmGold,
          surface: Colors.white,
        ),
      ),
      darkTheme: ThemeData(
        useMaterial3: true,
        brightness: Brightness.dark,
        scaffoldBackgroundColor: darkOnyx,
        colorScheme: ColorScheme.fromSeed(
          seedColor: emeraldPrimary,
          brightness: Brightness.dark,
          primary: const Color(0xFF188255),
          secondary: warmGold,
          surface: const Color(0xFF17221E),
        ),
      ),
      home: const MainNavigationScreen(),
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

  @override
  Widget build(BuildContext context) {
    if (_isLoading) {
      return const Scaffold(
        body: Center(child: CircularProgressIndicator(color: Color(0xFF0D5C3A))),
      );
    }

    return Scaffold(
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

  @override
  Widget build(BuildContext context) {
    final schedule = JsonPrayerDatabase.getScheduleForDate(_now);
    final headers = JsonPrayerDatabase.getHeaders();
    final monthNames = [
      '', 'জানুয়ারী', 'ফেব্রুয়ারী', 'মার্চ', 'এপ্রিল', 'মে', 'জুন',
      'জুলাই', 'আগষ্ট', 'সেপ্টেম্বর', 'অক্টোবর', 'নভেম্বর', 'ডিসেম্বর'
    ];

    final dateString =
        "${_toBengaliNumeral(_now.day.toString())} ${monthNames[_now.month]} ${_toBengaliNumeral(_now.year.toString())}";

    return Scaffold(
      appBar: AppBar(
        title: const Text('নামাজের ওয়াক্ত', style: TextStyle(fontWeight: FontWeight.bold)),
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
              Container(
                width: double.infinity,
                padding: const EdgeInsets.all(20),
                decoration: BoxDecoration(
                  gradient: const LinearGradient(
                    colors: [Color(0xFF0D5C3A), Color(0xFF1B8255)],
                    begin: Alignment.topLeft,
                    end: Alignment.bottomRight,
                  ),
                  borderRadius: BorderRadius.circular(20),
                  boxShadow: [
                    BoxShadow(
                      color: const Color(0xFF0D5C3A).withOpacity(0.3),
                      blurRadius: 14,
                      offset: const Offset(0, 6),
                    )
                  ],
                ),
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Text(
                      dateString,
                      style: const TextStyle(
                        color: Color(0xFFD4AF37),
                        fontSize: 18,
                        fontWeight: FontWeight.bold,
                      ),
                    ),
                    const SizedBox(height: 6),
                    const Text(
                      "বার্ষিক স্থায়ী নামাজের সময়সূচী (অফলাইন)",
                      style: TextStyle(color: Colors.white, fontSize: 13),
                    ),
                  ],
                ),
              ),
              const SizedBox(height: 16),
              Expanded(
                child: ListView.separated(
                  itemCount: headers.length - 1,
                  separatorBuilder: (_, __) => const SizedBox(height: 8),
                  itemBuilder: (context, index) {
                    final headerName = headers[index + 1];
                    final time = schedule[headerName] ?? '--';

                    return Container(
                      decoration: BoxDecoration(
                        color: Theme.of(context).colorScheme.surface,
                        borderRadius: BorderRadius.circular(14),
                        border: Border.all(color: Colors.black12, width: 0.8),
                        boxShadow: [
                          BoxShadow(
                            color: Colors.black.withOpacity(0.02),
                            blurRadius: 8,
                            offset: const Offset(0, 2),
                          )
                        ],
                      ),
                      child: ListTile(
                        dense: true,
                        leading: const CircleAvatar(
                          backgroundColor: Color(0x140D5C3A),
                          child: Icon(Icons.access_time_filled, color: Color(0xFF0D5C3A), size: 18),
                        ),
                        title: Text(
                          headerName,
                          style: const TextStyle(fontWeight: FontWeight.w600, fontSize: 14),
                        ),
                        trailing: Text(
                          _toBengaliNumeral(time),
                          style: const TextStyle(
                            fontSize: 16,
                            fontWeight: FontWeight.bold,
                            color: Color(0xFF0D5C3A),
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

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: const Text('ডিজিটাল তাসবীহ'),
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
              padding: const EdgeInsets.symmetric(horizontal: 24, vertical: 8),
              decoration: BoxDecoration(
                color: const Color(0xFFD4AF37).withOpacity(0.15),
                borderRadius: BorderRadius.circular(20),
              ),
              child: const Text(
                'সুবহানাল্লাহ • আলহামদুলিল্লাহ • আল্লাহু আকবার',
                style: TextStyle(
                  color: Color(0xFF9E7C10),
                  fontWeight: FontWeight.w600,
                ),
              ),
            ),
            const SizedBox(height: 48),
            GestureDetector(
              onTap: _incrementCounter,
              child: Container(
                width: 220,
                height: 220,
                decoration: BoxDecoration(
                  shape: BoxShape.circle,
                  color: const Color(0xFF0D5C3A),
                  boxShadow: [
                    BoxShadow(
                      color: const Color(0xFF0D5C3A).withOpacity(0.4),
                      blurRadius: 30,
                      offset: const Offset(0, 10),
                    ),
                  ],
                  border: Border.all(color: const Color(0xFFD4AF37), width: 4),
                ),
                child: Center(
                  child: Text(
                    '$_counter',
                    style: const TextStyle(
                      color: Colors.white,
                      fontSize: 54,
                      fontWeight: FontWeight.bold,
                    ),
                  ),
                ),
              ),
            ),
            const SizedBox(height: 32),
            const Text("গণনা করতে বৃত্তে স্পর্শ করুন", style: TextStyle(color: Colors.grey, fontSize: 14)),
          ],
        ),
      ),
    );
  }
}

class MonthlyTimetableScreen extends StatelessWidget {
  const MonthlyTimetableScreen({super.key});

  @override
  Widget build(BuildContext context) {
    final now = DateTime.now();
    final daysInMonth = DateUtils.getDaysInMonth(now.year, now.month);
    final monthNames = [
      '', 'জানুয়ারী', 'ফেব্রুয়ারী', 'মার্চ', 'এপ্রিল', 'মে', 'জুন',
      'জুলাই', 'আগষ্ট', 'সেপ্টেম্বর', 'অক্টোবর', 'নভেম্বর', 'ডিসেম্বর'
    ];

    return Scaffold(
      appBar: AppBar(
        title: Text('${monthNames[now.month]} ক্যালেন্ডার'),
      ),
      body: ListView.builder(
        padding: const EdgeInsets.all(12),
        itemCount: daysInMonth,
        itemBuilder: (context, index) {
          final dayDate = DateTime(now.year, now.month, index + 1);
          final s = JsonPrayerDatabase.getScheduleForDate(dayDate);
          final bool isToday = dayDate.day == now.day;

          return Card(
            elevation: isToday ? 2 : 0.5,
            color: isToday ? const Color(0x180D5C3A) : Theme.of(context).cardColor,
            margin: const EdgeInsets.only(bottom: 6),
            child: Padding(
              padding: const EdgeInsets.symmetric(horizontal: 14, vertical: 10),
              child: Row(
                mainAxisAlignment: MainAxisAlignment.spaceBetween,
                children: [
                  Text(
                    '${(index + 1).toString().padLeft(2, '0')} ${monthNames[now.month]}',
                    style: TextStyle(
                      fontWeight: FontWeight.bold,
                      color: isToday ? const Color(0xFF0D5C3A) : null,
                    ),
                  ),
                  Text('ফজর: ${s["সেহরী শেষ ফযর আরম্ভ"] ?? ""}'),
                  Text('জোহর: ${s["জোহর বা জুমা আরম্ভ"] ?? ""}'),
                  Text('মাগরিব: ${s["ইফতার বা মাগরিব আরম্ভ"] ?? ""}'),
                ],
              ),
            ),
          );
        },
      ),
    );
  }
}
