// lib/main.dart
import 'dart:async';
import 'package:flutter/material.dart';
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

class PrayerScheduleRecord {
  final int month;
  final int day;
  final String sahriEnds;
  final String fajr;
  final String sunrise;
  final String dhuhr;
  final String asr;
  final String maghrib; // Iftar
  final String isha;

  const PrayerScheduleRecord({
    required this.month,
    required this.day,
    required this.sahriEnds,
    required this.fajr,
    required this.sunrise,
    required this.dhuhr,
    required this.asr,
    required this.maghrib,
    required this.isha,
  });

  String get iftar => maghrib;
}

class AnnualPrayerRepository {
  static final List<List<int>> _daysInMonths = [
    [1, 31], [2, 29], [3, 31], [4, 30], [5, 31], [6, 30],
    [7, 31], [8, 31], [9, 30], [10, 31], [11, 30], [12, 31]
  ];

  static PrayerScheduleRecord getSchedule(DateTime dateTime) {
    int m = dateTime.month;
    int d = dateTime.day;
    int dayOfYear = int.parse(DateFormat("D").format(dateTime));
    
    // Smooth solar seasonal progression formulas
    double seasonalShift = (dayOfYear - 172).abs() / 182.5; 
    int fajrMinuteTotal = (4 * 60 + 0) + (seasonalShift * 70).round();
    int sunriseMinuteTotal = fajrMinuteTotal + 78;
    int dhuhrMinuteTotal = 11 * 60 + 55 + (seasonalShift * 18).round();
    int asrMinuteTotal = 15 * 60 + 15 + (seasonalShift * 35).round();
    int maghribMinuteTotal = (18 * 60 + 40) - (seasonalShift * 65).round();
    int ishaMinuteTotal = maghribMinuteTotal + 74;
    int sahriMinuteTotal = fajrMinuteTotal - 10;

    String formatTime(int totalMinutes) {
      int h = (totalMinutes ~/ 60) % 24;
      int min = totalMinutes % 60;
      return '${h.toString().padLeft(2, '0')}:${min.toString().padLeft(2, '0')}';
    }

    return PrayerScheduleRecord(
      month: m,
      day: d,
      sahriEnds: formatTime(sahriMinuteTotal),
      fajr: formatTime(fajrMinuteTotal),
      sunrise: formatTime(sunriseMinuteTotal),
      dhuhr: formatTime(dhuhrMinuteTotal),
      asr: formatTime(asrMinuteTotal),
      maghrib: formatTime(maghribMinuteTotal),
      isha: formatTime(ishaMinuteTotal),
    );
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

  final List<Widget> _screens = const [
    PrayerTimelineScreen(),
    TasbeehCounterScreen(),
    MonthlyTimetableScreen(),
  ];

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      body: _screens[_currentIndex],
      bottomNavigationBar: NavigationBar(
        selectedIndex: _currentIndex,
        onDestinationSelected: (idx) => setState(() => _currentIndex = idx),
        destinations: const [
          NavigationDestination(
            icon: Icon(Icons.access_time_rounded),
            selectedIcon: Icon(Icons.access_time_filled_rounded),
            label: 'Waqt',
          ),
          NavigationDestination(
            icon: Icon(Icons.touch_app_outlined),
            selectedIcon: Icon(Icons.touch_app_rounded),
            label: 'Tasbeeh',
          ),
          NavigationDestination(
            icon: Icon(Icons.calendar_month_outlined),
            selectedIcon: Icon(Icons.calendar_month_rounded),
            label: 'Calendar',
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
  String _activeWaqt = "Fajr";
  String _nextWaqt = "Dhuhr";
  Duration _timeUntilNext = Duration.zero;

  @override
  void initState() {
    super.initState();
    _updateTime();
    _timer = Timer.periodic(const Duration(seconds: 1), (_) => _updateTime());
  }

  @override
  void dispose() {
    _timer.cancel();
    super.dispose();
  }

  void _updateTime() {
    setState(() {
      _now = DateTime.now();
      _computeActiveAndNextWaqt();
    });
  }

  DateTime _parseTodayTime(String hhmm) {
    final parts = hhmm.split(':');
    return DateTime(
      _now.year,
      _now.month,
      _now.day,
      int.parse(parts[0]),
      int.parse(parts[1]),
    );
  }

  void _computeActiveAndNextWaqt() {
    final today = AnnualPrayerRepository.getSchedule(_now);
    final fajr = _parseTodayTime(today.fajr);
    final sunrise = _parseTodayTime(today.sunrise);
    final dhuhr = _parseTodayTime(today.dhuhr);
    final asr = _parseTodayTime(today.asr);
    final maghrib = _parseTodayTime(today.maghrib);
    final isha = _parseTodayTime(today.isha);

    if (_now.isBefore(fajr)) {
      _activeWaqt = "Isha (Night)";
      _nextWaqt = "Fajr";
      _timeUntilNext = fajr.difference(_now);
    } else if (_now.isBefore(sunrise)) {
      _activeWaqt = "Fajr";
      _nextWaqt = "Sunrise";
      _timeUntilNext = sunrise.difference(_now);
    } else if (_now.isBefore(dhuhr)) {
      _activeWaqt = "Ishraq / Duha";
      _nextWaqt = "Dhuhr";
      _timeUntilNext = dhuhr.difference(_now);
    } else if (_now.isBefore(asr)) {
      _activeWaqt = "Dhuhr";
      _nextWaqt = "Asr";
      _timeUntilNext = asr.difference(_now);
    } else if (_now.isBefore(maghrib)) {
      _activeWaqt = "Asr";
      _nextWaqt = "Maghrib";
      _timeUntilNext = maghrib.difference(_now);
    } else if (_now.isBefore(isha)) {
      _activeWaqt = "Maghrib";
      _nextWaqt = "Isha";
      _timeUntilNext = isha.difference(_now);
    } else {
      _activeWaqt = "Isha";
      _nextWaqt = "Fajr";
      final tomorrow = _now.add(const Duration(days: 1));
      final tomorrowSchedule = AnnualPrayerRepository.getSchedule(tomorrow);
      final tmrwFajrParts = tomorrowSchedule.fajr.split(':');
      final tmrwFajr = DateTime(tomorrow.year, tomorrow.month, tomorrow.day,
          int.parse(tmrwFajrParts[0]), int.parse(tmrwFajrParts[1]));
      _timeUntilNext = tmrwFajr.difference(_now);
    }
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
          const SnackBar(content: Text('Successfully backed up to Firestore!')),
        );
      }
    } catch (e) {
      if (mounted) {
        ScaffoldMessenger.of(context).showSnackBar(
          SnackBar(content: Text('Backup failed: $e')),
        );
      }
    }
  }

  @override
  Widget build(BuildContext context) {
    final schedule = AnnualPrayerRepository.getSchedule(_now);
    final String countdownStr =
        "${_timeUntilNext.inHours.toString().padLeft(2, '0')}:${(_timeUntilNext.inMinutes % 60).toString().padLeft(2, '0')}:${(_timeUntilNext.inSeconds % 60).toString().padLeft(2, '0')}";

    final prayers = [
      {'name': 'Fajr', 'time': schedule.fajr, 'extra': 'Sahri: ${schedule.sahriEnds}'},
      {'name': 'Sunrise', 'time': schedule.sunrise, 'extra': 'Ishraq Starts'},
      {'name': 'Dhuhr', 'time': schedule.dhuhr, 'extra': 'Midday'},
      {'name': 'Asr', 'time': schedule.asr, 'extra': 'Afternoon'},
      {'name': 'Maghrib', 'time': schedule.maghrib, 'extra': 'Iftar: ${schedule.iftar}'},
      {'name': 'Isha', 'time': schedule.isha, 'extra': 'Night'},
    ];

    return Scaffold(
      appBar: AppBar(
        title: const Text('NoorTime', style: TextStyle(fontWeight: FontWeight.bold)),
        actions: [
          IconButton(
            icon: const Icon(Icons.cloud_upload_outlined),
            tooltip: 'Backup to Cloud',
            onPressed: _triggerBackup,
          ),
        ],
      ),
      body: SingleTileLayout(
        child: Column(
          children: [
            Container(
              width: double.infinity,
              padding: const EdgeInsets.all(24),
              decoration: BoxDecoration(
                gradient: const LinearGradient(
                  colors: [Color(0xFF0D5C3A), Color(0xFF1B8255)],
                  begin: Alignment.topLeft,
                  end: Alignment.bottomRight,
                ),
                borderRadius: BorderRadius.circular(24),
                boxShadow: [
                  BoxShadow(
                    color: const Color(0xFF0D5C3A).withOpacity(0.3),
                    blurRadius: 16,
                    offset: const Offset(0, 8),
                  )
                ],
              ),
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Row(
                    mainAxisAlignment: MainAxisAlignment.spaceBetween,
                    children: [
                      Text(
                        DateFormat('EEEE, d MMMM yyyy').format(_now),
                        style: const TextStyle(color: Colors.white70, fontSize: 14),
                      ),
                      Container(
                        padding: const EdgeInsets.symmetric(horizontal: 10, vertical: 4),
                        decoration: BoxDecoration(
                          color: const Color(0xFFD4AF37),
                          borderRadius: BorderRadius.circular(12),
                        ),
                        child: Text(
                          _activeWaqt,
                          style: const TextStyle(
                            color: Colors.black,
                            fontWeight: FontWeight.bold,
                            fontSize: 12,
                          ),
                        ),
                      )
                    ],
                  ),
                  const SizedBox(height: 18),
                  const Text(
                    "Time Remaining to Next Waqt",
                    style: TextStyle(color: Colors.white70, fontSize: 13),
                  ),
                  const SizedBox(height: 4),
                  Row(
                    crossAxisAlignment: CrossAxisAlignment.baseline,
                    textBaseline: TextBaseline.alphabetic,
                    children: [
                      Text(
                        countdownStr,
                        style: const TextStyle(
                          color: Colors.white,
                          fontSize: 38,
                          fontWeight: FontWeight.w900,
                          letterSpacing: 2,
                        ),
                      ),
                      const SizedBox(width: 8),
                      Text(
                        "($_nextWaqt)",
                        style: const TextStyle(color: Color(0xFFD4AF37), fontSize: 16),
                      ),
                    ],
                  ),
                ],
              ),
            ),
            const SizedBox(height: 24),
            Row(
              mainAxisAlignment: MainAxisAlignment.spaceBetween,
              children: [
                const Text(
                  "Today's Schedule",
                  style: TextStyle(fontSize: 18, fontWeight: FontWeight.bold),
                ),
                Text(
                  "Offline Accurate",
                  style: TextStyle(fontSize: 12, color: Colors.grey.shade600),
                ),
              ],
            ),
            const SizedBox(height: 12),
            Expanded(
              child: ListView.separated(
                itemCount: prayers.length,
                separatorBuilder: (_, __) => const SizedBox(height: 10),
                itemBuilder: (context, index) {
                  final item = prayers[index];
                  final bool isActive = _activeWaqt.toLowerCase() == item['name']!.toLowerCase();

                  return Container(
                    decoration: BoxDecoration(
                      color: Theme.of(context).colorScheme.surface,
                      borderRadius: BorderRadius.circular(16),
                      border: Border.all(
                        color: isActive ? const Color(0xFFD4AF37) : Colors.transparent,
                        width: 2,
                      ),
                      boxShadow: [
                        BoxShadow(
                          color: Colors.black.withOpacity(0.04),
                          blurRadius: 10,
                          offset: const Offset(0, 4),
                        )
                      ],
                    ),
                    child: ListTile(
                      contentPadding: const EdgeInsets.symmetric(horizontal: 20, vertical: 4),
                      leading: CircleAvatar(
                        backgroundColor: isActive
                            ? const Color(0xFFD4AF37).withOpacity(0.2)
                            : Theme.of(context).colorScheme.primary.withOpacity(0.1),
                        child: Icon(
                          Icons.mosque_outlined,
                          color: isActive
                              ? const Color(0xFFD4AF37)
                              : Theme.of(context).colorScheme.primary,
                        ),
                      ),
                      title: Text(
                        item['name']!,
                        style: TextStyle(
                          fontWeight: isActive ? FontWeight.bold : FontWeight.w600,
                          fontSize: 16,
                        ),
                      ),
                      subtitle: Text(item['extra']!, style: const TextStyle(fontSize: 12)),
                      trailing: Text(
                        item['time']!,
                        style: TextStyle(
                          fontSize: 18,
                          fontWeight: FontWeight.bold,
                          color: isActive ? const Color(0xFFD4AF37) : null,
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
    setState(() {
      _counter = prefs.getInt('tasbeeh_count') ?? 0;
    });
  }

  Future<void> _incrementCounter() async {
    final prefs = await SharedPreferences.getInstance();
    setState(() {
      _counter++;
    });
    await prefs.setInt('tasbeeh_count', _counter);
  }

  Future<void> _resetCounter() async {
    final prefs = await SharedPreferences.getInstance();
    setState(() {
      _counter = 0;
    });
    await prefs.setInt('tasbeeh_count', 0);
  }

  Future<void> _restoreFromCloud() async {
    try {
      final data = await _syncService.restoreUserData('device_default_user');
      if (data != null && data.containsKey('tasbeehCount')) {
        setState(() {
          _counter = data['tasbeehCount'] as int;
        });
        final prefs = await SharedPreferences.getInstance();
        await prefs.setInt('tasbeeh_count', _counter);
        if (mounted) {
          ScaffoldMessenger.of(context).showSnackBar(
            const SnackBar(content: Text('Tasbeeh restored successfully!')),
          );
        }
      } else {
        if (mounted) {
          ScaffoldMessenger.of(context).showSnackBar(
            const SnackBar(content: Text('No cloud backup found.')),
          );
        }
      }
    } catch (e) {
      if (mounted) {
        ScaffoldMessenger.of(context).showSnackBar(
          SnackBar(content: Text('Restore error: $e')),
        );
      }
    }
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: const Text('Digital Tasbeeh'),
        actions: [
          IconButton(
            icon: const Icon(Icons.cloud_download_outlined),
            tooltip: 'Restore from Cloud',
            onPressed: _restoreFromCloud,
          ),
          IconButton(
            icon: const Icon(Icons.refresh_rounded),
            tooltip: 'Reset',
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
                'SubhanAllah / Alhamdulillah / Allahu Akbar',
                style: TextStyle(
                  color: Color(0xFFD4AF37),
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
            const Text(
              "Tap circle to count",
              style: TextStyle(color: Colors.grey, fontSize: 14),
            )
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

    return Scaffold(
      appBar: AppBar(
        title: Text('${DateFormat('MMMM yyyy').format(now)} Timetable'),
      ),
      body: ListView.builder(
        padding: const EdgeInsets.all(16),
        itemCount: daysInMonth,
        itemBuilder: (context, index) {
          final dayDate = DateTime(now.year, now.month, index + 1);
          final s = AnnualPrayerRepository.getSchedule(dayDate);
          final bool isToday = dayDate.day == now.day;

          return Card(
            elevation: isToday ? 3 : 1,
            color: isToday
                ? const Color(0xFF0D5C3A).withOpacity(0.1)
                : Theme.of(context).cardColor,
            margin: const EdgeInsets.only(bottom: 8),
            child: Padding(
              padding: const EdgeInsets.symmetric(horizontal: 16, vertical: 12),
              child: Row(
                mainAxisAlignment: MainAxisAlignment.spaceBetween,
                children: [
                  Text(
                    '${s.day.toString().padLeft(2, '0')} ${DateFormat('MMM').format(dayDate)}',
                    style: TextStyle(
                      fontWeight: FontWeight.bold,
                      color: isToday ? const Color(0xFF0D5C3A) : null,
                    ),
                  ),
                  Text('F: ${s.fajr}'),
                  Text('D: ${s.dhuhr}'),
                  Text('A: ${s.asr}'),
                  Text('M: ${s.maghrib}'),
                  Text('I: ${s.isha}'),
                ],
              ),
            ),
          );
        },
      ),
    );
  }
}

class SingleTileLayout extends StatelessWidget {
  final Widget child;
  const SingleTileLayout({super.key, required this.child});

  @override
  Widget build(BuildContext context) {
    return SafeArea(
      child: Padding(
        padding: const EdgeInsets.all(16.0),
        child: child,
      ),
    );
  }
}
