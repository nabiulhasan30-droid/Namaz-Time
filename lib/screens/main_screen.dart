import 'dart:async';
import 'dart:math';
import 'dart:ui' as ui;
import 'package:flutter/material.dart';
import 'package:intl/intl.dart';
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

  // ২৪ ঘণ্টার সময় বিন্যাসে কনভার্ট করার সঠিক ও নির্ভরযোগ্য লজিক
  int _timeStringToMinutes(String timeStr, int index) {
    try {
      final parts = timeStr.trim().split('-');
      if (parts.length == 2) {
        int h = int.parse(parts[0]);
        int m = int.parse(parts[1]);

        // index:
        // 0: সেহরী শেষ ফযর আরম্ভ (AM)
        // 1: ফযর শেষ (AM)
        // 2: ইশরাক আরম্ভ (AM)
        // 3: চাশত আরম্ভ (AM)
        // 4: জোয়াল আরম্ভ (AM: 11:xx)
        // 5: জোহর আরম্ভ (PM: 11:xx / 12:xx) -> 12:xx বা 1:xx হলে PM
        // 6: আসর আরম্ভ (PM)
        // 7: আসর শেষ (PM)
        // 8: ইফতার বা মাগরিব আরম্ভ (PM)
        // 9: আওয়াবিন শেষ ইশা আরম্ভ (PM)
        // 10: মধ্যরাত্রি বা তাহাজ্জুদ আরম্ভ (PM: 10:xx/11:xx)
        if (index >= 5 && index <= 9 && h < 11) {
          h += 12; // দুপুর ও বিকালের সময় (যেমন: ৩টা, ৪টা, ৫টা, ৬টা -> ১৫, ১৬, ১৭, ১৮)
        } else if (index == 10 && h < 12) {
          h += 12; // রাতের তাহাজ্জুদ (যেমন: ১০-৫৯ বা ১১-০০ -> ২২:৫৯ বা ২৩:০০)
        }
        return h * 60 + m;
      }
    } catch (_) {}
    return 0;
  }

  int _findUpcomingIndex(List<String> timesList) {
    int currentMinutes = _now.hour * 60 + _now.minute;
    for (int i = 0; i < timesList.length; i++) {
      int tMin = _timeStringToMinutes(timesList[i], i);
      if (tMin > currentMinutes) {
        return i;
      }
    }
    return 0; // দিনের সব শেষ হয়ে গেলে পরের দিনের প্রথম ওয়াক্ত (সেহরী/ফজর) আসন্ন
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
    final int upcomingIndex = _findUpcomingIndex(timesList);

    return Scaffold(
      appBar: AppBar(
        title: const Text('নামাজের ওয়াক্ত', style: TextStyle(fontWeight: FontWeight.bold, fontSize: 18)),
        centerTitle: true,
        toolbarHeight: 46,
      ),
      body: SafeArea(
        child: Padding(
          padding: const EdgeInsets.symmetric(horizontal: 10.0, vertical: 4.0),
          child: Column(
            children: [
              // ---------------- ১. স্লিম হেডার + ১২ সংখ্যার পূর্ণাঙ্গ অ্যানালগ ঘড়ি ----------------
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
                    // স্টাইলিশ অ্যানালগ ঘড়ি
                    Container(
                      width: 66,
                      height: 66,
                      decoration: BoxDecoration(
                        shape: BoxShape.circle,
                        color: Colors.black.withOpacity(0.25),
                        border: Border.all(color: currentTheme.accent, width: 2),
                        boxShadow: const [
                          BoxShadow(color: Colors.black26, blurRadius: 4, offset: Offset(0, 2))
                        ],
                      ),
                      child: CustomPaint(
                        painter: BengaliFullAnalogClockPainter(
                          dateTime: _now,
                          accentColor: currentTheme.accent,
                        ),
                      ),
                    ),
                    const SizedBox(width: 12),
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
                          Container(
                            padding: const EdgeInsets.symmetric(horizontal: 8, vertical: 2.5),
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
                    ),
                  ],
                ),
              ),
              const SizedBox(height: 6),

              // ---------------- ২. কার্ড লেআউট (১০টি জোড়ায় + তাহাজ্জুদ সেন্টারে) ----------------
              Expanded(
                child: LayoutBuilder(
                  builder: (context, constraints) {
                    final double availableHeight = constraints.maxHeight;
                    final double rowHeight = (availableHeight - 32) / 6;

                    Widget buildCard(int index, {double? width}) {
                      final headerName = headers[index + 1];
                      final time = schedule[headerName] ?? '--';
                      final bool isUpcoming = (index == upcomingIndex);

                      return AnimatedContainer(
                        duration: const Duration(milliseconds: 300),
                        width: width,
                        height: rowHeight,
                        padding: const EdgeInsets.symmetric(horizontal: 8, vertical: 3),
                        decoration: BoxDecoration(
                          color: isUpcoming
                              ? currentTheme.primary.withOpacity(0.18)
                              : currentTheme.cardBackground,
                          borderRadius: BorderRadius.circular(12),
                          border: Border.all(
                            color: isUpcoming
                                ? currentTheme.accent
                                : currentTheme.primary.withOpacity(0.25),
                            width: isUpcoming ? 2.0 : 1.0,
                          ),
                          boxShadow: [
                            BoxShadow(
                              color: isUpcoming
                                  ? currentTheme.accent.withOpacity(0.35)
                                  : (currentTheme.isDark ? Colors.black38 : Colors.black12),
                              blurRadius: isUpcoming ? 8 : 3,
                              offset: const Offset(0, 2),
                            )
                          ],
                        ),
                        child: Stack(
                          children: [
                            // ক্রমিক সংখ্যা
                            Positioned(
                              left: 0,
                              top: 0,
                              child: Container(
                                width: 17,
                                height: 17,
                                alignment: Alignment.center,
                                decoration: BoxDecoration(
                                  shape: BoxShape.circle,
                                  color: isUpcoming
                                      ? currentTheme.accent
                                      : currentTheme.primary.withOpacity(0.15),
                                ),
                                child: Text(
                                  _toBengaliNumeral('${index + 1}'),
                                  style: TextStyle(
                                    fontSize: 9.5,
                                    fontWeight: FontWeight.bold,
                                    color: isUpcoming ? Colors.black87 : currentTheme.primary,
                                  ),
                                ),
                              ),
                            ),
                            // আসন্ন মার্কার
                            if (isUpcoming)
                              Positioned(
                                right: 0,
                                top: 0,
                                child: Container(
                                  padding: const EdgeInsets.symmetric(horizontal: 6, vertical: 1.5),
                                  decoration: BoxDecoration(
                                    color: currentTheme.accent,
                                    borderRadius: BorderRadius.circular(6),
                                  ),
                                  child: const Text(
                                    "আসন্ন",
                                    style: TextStyle(
                                      fontSize: 8.5,
                                      fontWeight: FontWeight.bold,
                                      color: Colors.black87,
                                    ),
                                  ),
                                ),
                              ),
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
                                      color: isUpcoming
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
                                      color: isUpcoming ? currentTheme.accent : currentTheme.primary,
                                      shadows: isUpcoming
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
                    }

                    return Column(
                      mainAxisAlignment: MainAxisAlignment.spaceBetween,
                      children: [
                        // ১ম ৫টি রো (১০টি ওয়াক্ত দুই পাশে)
                        for (int r = 0; r < 5; r++)
                          Row(
                            children: [
                              Expanded(child: buildCard(r * 2)),
                              const SizedBox(width: 8),
                              Expanded(child: buildCard(r * 2 + 1)),
                            ],
                          ),
                        // ৬ষ্ঠ রো: তাহাজ্জুদ কার্ডটি পুরো মাঝ বরাবর
                        Row(
                          mainAxisAlignment: MainAxisAlignment.center,
                          children: [
                            buildCard(10, width: constraints.maxWidth * 0.65),
                          ],
                        ),
                      ],
                    );
                  },
                ),
              ),

              // ---------------- ৩. আকর্ষণীয় ও প্রিমিয়াম ডেভেলপার ফুটার ----------------
              Container(
                margin: const EdgeInsets.only(top: 4, bottom: 2),
                padding: const EdgeInsets.symmetric(vertical: 7, horizontal: 16),
                decoration: BoxDecoration(
                  gradient: LinearGradient(
                    colors: [
                      currentTheme.primary.withOpacity(0.15),
                      currentTheme.secondary.withOpacity(0.25)
                    ],
                  ),
                  borderRadius: BorderRadius.circular(14),
                  border: Border.all(color: currentTheme.accent.withOpacity(0.6), width: 1.2),
                  boxShadow: const [
                    BoxShadow(color: Colors.black12, blurRadius: 4, offset: Offset(0, 1))
                  ],
                ),
                child: Row(
                  mainAxisAlignment: MainAxisAlignment.center,
                  children: [
                    Icon(Icons.code_rounded, size: 15, color: currentTheme.accent),
                    const SizedBox(width: 6),
                    Text(
                      "App Developer: Nabiul Hasan - 9874818757",
                      textAlign: TextAlign.center,
                      style: TextStyle(
                        fontSize: 11.5,
                        fontWeight: FontWeight.w800,
                        color: currentTheme.isDark ? Colors.white : currentTheme.primary,
                        letterSpacing: 0.2,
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

// ---------------- ১ থেকে ১২ পর্যন্ত সম্পূর্ণ বাংলা সংখ্যাযুক্ত অ্যানালগ ঘড়ি ----------------
class BengaliFullAnalogClockPainter extends CustomPainter {
  final DateTime dateTime;
  final Color accentColor;

  BengaliFullAnalogClockPainter({required this.dateTime, required this.accentColor});

  @override
  void paint(Canvas canvas, Size size) {
    final center = Offset(size.width / 2, size.height / 2);
    final radius = size.width / 2;

    const numerals = [
      '১২', '১', '২', '৩', '৪', '৫',
      '৬', '৭', '৮', '৯', '১০', '১১'
    ];

    for (int i = 0; i < 12; i++) {
      final angle = (i * 30 - 90) * pi / 180;
      final pos = Offset(
        center.dx + (radius - 8.5) * cos(angle),
        center.dy + (radius - 8.5) * sin(angle),
      );

      final textPainter = TextPainter(
        text: TextSpan(
          text: numerals[i],
          style: TextStyle(
            color: (i % 3 == 0) ? accentColor : Colors.white.withOpacity(0.85),
            fontSize: (i % 3 == 0) ? 7.5 : 6.5,
            fontWeight: (i % 3 == 0) ? FontWeight.bold : FontWeight.w500,
          ),
        ),
        textDirection: ui.TextDirection.ltr,
      );
      textPainter.layout();
      textPainter.paint(canvas, pos - Offset(textPainter.width / 2, textPainter.height / 2));
    }

    // ঘণ্টা কাঁটা
    final hourAngle = ((dateTime.hour % 12 + dateTime.minute / 60) * 30 - 90) * pi / 180;
    final hourPaint = Paint()
      ..color = Colors.white
      ..strokeWidth = 2.2
      ..strokeCap = StrokeCap.round;
    canvas.drawLine(center, center + Offset(cos(hourAngle), sin(hourAngle)) * (radius * 0.42), hourPaint);

    // মিনিট কাঁটা
    final minAngle = ((dateTime.minute + dateTime.second / 60) * 6 - 90) * pi / 180;
    final minPaint = Paint()
      ..color = accentColor
      ..strokeWidth = 1.5
      ..strokeCap = StrokeCap.round;
    canvas.drawLine(center, center + Offset(cos(minAngle), sin(minAngle)) * (radius * 0.62), minPaint);

    // সেকেন্ড কাঁটা
    final secAngle = (dateTime.second * 6 - 90) * pi / 180;
    final secPaint = Paint()
      ..color = Colors.redAccent
      ..strokeWidth = 1.0;
    canvas.drawLine(center, center + Offset(cos(secAngle), sin(secAngle)) * (radius * 0.72), secPaint);

    // সেন্ট্রাল ডট
    final centerDot = Paint()..color = accentColor;
    canvas.drawCircle(center, 2.0, centerDot);
  }

  @override
  bool shouldRepaint(covariant BengaliFullAnalogClockPainter oldDelegate) => true;
}
