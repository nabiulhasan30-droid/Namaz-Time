import 'dart:async';
import 'dart:math';
import 'package:flutter/material.dart';
import 'package:intl/intl.dart';
import 'package:shared_preferences/shared_preferences.dart';
import 'package:cloud_firestore/cloud_firestore.dart';
import '../models/app_theme.dart';
import '../services/prayer_database.dart';

class MainPrayerScreen extends StatefulWidget {
  const MainPrayerScreen({super.key});

  @override
  State<MainPrayerScreen> createState() => _MainPrayerScreenState();
}

class _MainPrayerScreenState extends State<MainPrayerScreen> {
  late Timer _timer;
  DateTime _now = DateTime.now();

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

  int _timeStringToMinutes(String timeStr, int index) {
    try {
      final parts = timeStr.trim().split('-');
      if (parts.length == 2) {
        int h = int.parse(parts[0]);
        int m = int.parse(parts[1]);
        // PM offset adjustment based on prayer chronological sequence
        if (index >= 5 && index <= 9 && h < 12) {
          h += 12;
        } else if (index == 10 && h < 12) {
          h += 12; // মধ্যরাত্রি / তাহাজ্জুদ
        }
        return h * 60 + m;
      }
    } catch (_) {}
    return 0;
  }

  int _findUpcomingOrActiveIndex(List<String> timesList) {
    int currentMinutes = _now.hour * 60 + _now.minute;
    for (int i = 0; i < timesList.length; i++) {
      int tMin = _timeStringToMinutes(timesList[i], i);
      if (tMin >= currentMinutes) {
        return i;
      }
    }
    return 0; // দিনের সব শেষ হলে পরবর্তী ফজরে ফিরে যাবে
  }

  Future<void> _backupToCloud() async {
    try {
      final prefs = await SharedPreferences.getInstance();
      int tasbeeh = prefs.getInt('tasbeeh_count') ?? 0;
      await FirebaseFirestore.instance.collection('users').doc('device_default_user').set({
        'tasbeehCount': tasbeeh,
        'lastUpdated': FieldValue.serverTimestamp(),
      }, SetOptions(merge: true));

      if (mounted) {
        ScaffoldMessenger.of(context).showSnackBar(
          const SnackBar(content: Text('ক্লাউডে ব্যাকআপ সফল হয়েছে!')),
        );
      }
    } catch (e) {
      if (mounted) {
        ScaffoldMessenger.of(context).showSnackBar(
          SnackBar(content: Text('ব্যাকআপ ব্যর্থ: $e')),
        );
      }
    }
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
        "${_toBengaliNumeral(_now.day.toString())} ই ${monthNames[_now.month]} ${_toBengaliNumeral(_now.year.toString())}";
    final weekdaysBn = ['সোমবার', 'মঙ্গলবার', 'বুধবার', 'বৃহস্পতিবার', 'শুক্রবার', 'শনিবার', 'রবিবার'];
    final currentDayBn = weekdaysBn[_now.weekday - 1];

    List<String> timesList = [];
    for (int i = 1; i < headers.length; i++) {
      timesList.add(schedule[headers[i]] ?? "00-00");
    }
    final int activeIndex = _findUpcomingOrActiveIndex(timesList);

    return Scaffold(
      appBar: AppBar(
        title: const Text('নামাজের ওয়াক্ত', style: TextStyle(fontWeight: FontWeight.bold, fontSize: 18)),
        centerTitle: true,
        toolbarHeight: 46,
        actions: [
          IconButton(
            icon: const Icon(Icons.cloud_upload_outlined, size: 22),
            tooltip: 'ক্লাউড ব্যাকআপ',
            onPressed: _backupToCloud,
          ),
        ],
      ),
      body: SafeArea(
        child: Padding(
          padding: const EdgeInsets.symmetric(horizontal: 10.0, vertical: 4.0),
          child: Column(
            children: [
              // ---------------- ১. স্টাইলিশ স্লিম হেডার + বাংলা অ্যানালগ ঘড়ি ----------------
              Container(
                width: double.infinity,
                padding: const EdgeInsets.symmetric(horizontal: 14, vertical: 8),
                decoration: BoxDecoration(
                  gradient: LinearGradient(
                    colors: [
                      currentTheme.primary,
                      currentTheme.secondary,
                      currentTheme.accent.withOpacity(0.85)
                    ],
                    begin: Alignment.topLeft,
                    end: Alignment.bottomRight,
                  ),
                  borderRadius: BorderRadius.circular(16),
                  border: Border.all(color: currentTheme.accent, width: 1.5),
                  boxShadow: [
                    BoxShadow(
                      color: currentTheme.primary.withOpacity(0.35),
                      blurRadius: 10,
                      offset: const Offset(0, 3),
                    )
                  ],
                ),
                child: Row(
                  children: [
                    // বাংলা অ্যানালগ ক্লক উইজেট
                    Container(
                      width: 58,
                      height: 58,
                      decoration: BoxDecoration(
                        shape: BoxShape.circle,
                        color: Colors.black.withOpacity(0.2),
                        border: Border.all(color: currentTheme.accent, width: 2),
                        boxShadow: const [
                          BoxShadow(color: Colors.black26, blurRadius: 4, offset: Offset(0, 2))
                        ],
                      ),
                      child: CustomPaint(
                        painter: BengaliAnalogClockPainter(
                          dateTime: _now,
                          accentColor: currentTheme.accent,
                        ),
                      ),
                    ),
                    const SizedBox(width: 12),
                    // টাইটেল ও তারিখ
                    Expanded(
                      child: Column(
                        crossAxisAlignment: CrossAxisAlignment.start,
                        mainAxisSize: MainAxisSize.min,
                        children: [
                          Text(
                            "কলকাতার সময় অনুসারে নামাজের সময়সূচী",
                            style: TextStyle(
                              color: currentTheme.accent,
                              fontSize: 13.5,
                              fontWeight: FontWeight.w900,
                              letterSpacing: 0.2,
                            ),
                          ),
                          const SizedBox(height: 3),
                          Row(
                            children: [
                              Container(
                                padding: const EdgeInsets.symmetric(horizontal: 7, vertical: 2),
                                decoration: BoxDecoration(
                                  color: Colors.black.withOpacity(0.25),
                                  borderRadius: BorderRadius.circular(8),
                                ),
                                child: Text(
                                  "$currentDayBn 🌙 $dateString",
                                  style: const TextStyle(
                                    color: Colors.white,
                                    fontSize: 11.5,
                                    fontWeight: FontWeight.w700,
                                  ),
                                ),
                              ),
                            ],
                          ),
                        ],
                      ),
                    ),
                  ],
                ),
              ),
              const SizedBox(height: 6),

              // ---------------- ২. স্লিম ও কালারফুল কার্ড ভিউ (No Scroll Fit) ----------------
              Expanded(
                child: LayoutBuilder(
                  builder: (context, constraints) {
                    return GridView.builder(
                      physics: const NeverScrollableScrollPhysics(), // এক স্ক্রিনে ফিট, নো স্ক্রোল
                      gridDelegate: SliverGridDelegateWithFixedCrossAxisCount(
                        crossAxisCount: 2,
                        crossAxisSpacing: 8,
                        mainAxisSpacing: 6,
                        childAspectRatio: (constraints.maxWidth / 2) / ((constraints.maxHeight - 30) / 6),
                      ),
                      itemCount: headers.length - 1,
                      itemBuilder: (context, index) {
                        final headerName = headers[index + 1];
                        final time = schedule[headerName] ?? '--';
                        final bool isHighlighted = (index == activeIndex);

                        return AnimatedContainer(
                          duration: const Duration(milliseconds: 300),
                          padding: const EdgeInsets.symmetric(horizontal: 8, vertical: 4),
                          decoration: BoxDecoration(
                            color: isHighlighted
                                ? currentTheme.primary.withOpacity(0.18)
                                : currentTheme.cardBackground,
                            borderRadius: BorderRadius.circular(12),
                            border: Border.all(
                              color: isHighlighted
                                  ? currentTheme.accent
                                  : currentTheme.primary.withOpacity(0.25),
                              width: isHighlighted ? 2.0 : 1.0,
                            ),
                            boxShadow: [
                              BoxShadow(
                                color: isHighlighted
                                    ? currentTheme.accent.withOpacity(0.35)
                                    : (currentTheme.isDark ? Colors.black38 : Colors.black12),
                                blurRadius: isHighlighted ? 8 : 3,
                                offset: const Offset(0, 2),
                              )
                            ],
                          ),
                          child: Stack(
                            children: [
                              // ক্রমিক নম্বর (১, ২, ৩...)
                              Positioned(
                                left: 0,
                                top: 0,
                                child: Container(
                                  width: 17,
                                  height: 17,
                                  alignment: Alignment.center,
                                  decoration: BoxDecoration(
                                    shape: BoxShape.circle,
                                    color: isHighlighted
                                        ? currentTheme.accent
                                        : currentTheme.primary.withOpacity(0.15),
                                  ),
                                  child: Text(
                                    _toBengaliNumeral('${index + 1}'),
                                    style: TextStyle(
                                      fontSize: 10,
                                      fontWeight: FontWeight.bold,
                                      color: isHighlighted ? Colors.black87 : currentTheme.primary,
                                    ),
                                  ),
                                ),
                              ),
                              // অ্যাক্টিভ মার্কার ট্যাগ
                              if (isHighlighted)
                                Positioned(
                                  right: 0,
                                  top: 0,
                                  child: Container(
                                    padding: const EdgeInsets.symmetric(horizontal: 5, vertical: 1),
                                    decoration: BoxDecoration(
                                      color: currentTheme.accent,
                                      borderRadius: BorderRadius.circular(6),
                                    ),
                                    child: const Text(
                                      "চলতি / আসন্ন",
                                      style: TextStyle(
                                        fontSize: 8.5,
                                        fontWeight: FontWeight.bold,
                                        color: Colors.black87,
                                      ),
                                    ),
                                  ),
                                ),
                              // ওয়াক্তের নাম ও সময়
                              Center(
                                child: Column(
                                  mainAxisAlignment: MainAxisAlignment.center,
                                  children: [
                                    Text(
                                      headerName,
                                      textAlign: TextAlign.center,
                                      maxLines: 1,
                                      overflow: TextOverflow.ellipsis,
                                      style: TextStyle(
                                        fontWeight: FontWeight.bold,
                                        fontSize: 11.5,
                                        color: isHighlighted
                                            ? currentTheme.primary
                                            : (currentTheme.isDark ? Colors.white70 : Colors.black87),
                                      ),
                                    ),
                                    const SizedBox(height: 1),
                                    Text(
                                      _toBengaliNumeral(time),
                                      style: TextStyle(
                                        fontSize: 16.5,
                                        fontWeight: FontWeight.w900,
                                        color: isHighlighted ? currentTheme.accent : currentTheme.primary,
                                        shadows: isHighlighted
                                            ? [Shadow(color: currentTheme.primary.withOpacity(0.3), blurRadius: 4)]
                                            : null,
                                      ),
                                    ),
                                  ],
                                ),
                              ),
                            ],
                          ),
                        );
                      },
                    );
                  },
                ),
              ),

              // ---------------- ৩. আকর্ষণীয় প্রিমিয়াম ফুটার ----------------
              Container(
                margin: const EdgeInsets.only(top: 4, bottom: 2),
                padding: const EdgeInsets.symmetric(vertical: 6, horizontal: 12),
                decoration: BoxDecoration(
                  gradient: LinearGradient(
                    colors: [
                      currentTheme.primary.withOpacity(0.12),
                      currentTheme.secondary.withOpacity(0.2)
                    ],
                  ),
                  borderRadius: BorderRadius.circular(12),
                  border: Border.all(color: currentTheme.accent.withOpacity(0.5), width: 1.2),
                  boxShadow: const [
                    BoxShadow(color: Colors.black12, blurRadius: 4, offset: Offset(0, 1))
                  ],
                ),
                child: Row(
                  mainAxisAlignment: MainAxisAlignment.center,
                  children: [
                    Icon(Icons.verified, size: 13, color: currentTheme.accent),
                    const SizedBox(width: 5),
                    Flexible(
                      child: Text(
                        "সৌজন্যে: মহঃ মনোয়ার রহমান ৭৮৭২১১৫৮৮৭  |  App Developer: Nabiul Hasan - 9874818757",
                        textAlign: TextAlign.center,
                        maxLines: 1,
                        overflow: TextOverflow.ellipsis,
                        style: TextStyle(
                          fontSize: 10.5,
                          fontWeight: FontWeight.bold,
                          color: currentTheme.isDark ? Colors.white : currentTheme.primary,
                          letterSpacing: 0.1,
                        ),
                      ),
                    ),
                  ],
                ),
              ),
            ],
          ),
        ),
      ),
    );
  }
}

// ---------------- বাংলা হরফে অ্যানালগ ঘড়ির কাস্টম পেইন্টার ----------------
class BengaliAnalogClockPainter extends CustomPainter {
  final DateTime dateTime;
  final Color accentColor;

  BengaliAnalogClockPainter({required this.dateTime, required this.accentColor});

  @override
  void paint(Canvas canvas, Size size) {
    final center = Offset(size.width / 2, size.height / 2);
    final radius = size.width / 2;

    // ডায়াল মার্কার্স (১২, ৩, ৬, ৯)
    final textPainter = TextPainter(textDirection: TextDirection.ltr);
    const numerals = {'১২': 12, '৩': 3, '৬': 6, '৯': 9};
    numerals.forEach((txt, val) {
      final angle = (val * 30 - 90) * pi / 180;
      final pos = Offset(
        center.dx + (radius - 9) * cos(angle),
        center.dy + (radius - 9) * sin(angle),
      );
      textPainter.text = TextSpan(
        text: txt,
        style: const TextStyle(
          color: Colors.white,
          fontSize: 8.5,
          fontWeight: FontWeight.bold,
        ),
      );
      textPainter.layout();
      textPainter.paint(canvas, pos - Offset(textPainter.width / 2, textPainter.height / 2));
    });

    // ঘণ্টা কাঁটা
    final hourAngle = ((dateTime.hour % 12 + dateTime.minute / 60) * 30 - 90) * pi / 180;
    final hourPaint = Paint()
      ..color = Colors.white
      ..strokeWidth = 2.4
      ..strokeCap = StrokeCap.round;
    canvas.drawLine(center, center + Offset(cos(hourAngle), sin(hourAngle)) * (radius * 0.45), hourPaint);

    // মিনিট কাঁটা
    final minAngle = ((dateTime.minute + dateTime.second / 60) * 6 - 90) * pi / 180;
    final minPaint = Paint()
      ..color = accentColor
      ..strokeWidth = 1.6
      ..strokeCap = StrokeCap.round;
    canvas.drawLine(center, center + Offset(cos(minAngle), sin(minAngle)) * (radius * 0.65), minPaint);

    // সেকেন্ড কাঁটা
    final secAngle = (dateTime.second * 6 - 90) * pi / 180;
    final secPaint = Paint()
      ..color = Colors.redAccent
      ..strokeWidth = 1.0;
    canvas.drawLine(center, center + Offset(cos(secAngle), sin(secAngle)) * (radius * 0.75), secPaint);

    // সেন্ট্রাল ডট
    final centerDot = Paint()..color = accentColor;
    canvas.drawCircle(center, 2.2, centerDot);
  }

  @override
  bool shouldRepaint(covariant BengaliAnalogClockPainter oldDelegate) => true;
}
