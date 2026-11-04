import 'dart:async';
import 'dart:math';
import 'dart:ui' as ui;
import 'package:flutter/material.dart';
import 'package:intl/intl.dart';
import '../models/app_theme.dart';
import '../services/prayer_database.dart';
import 'tasbeeh_screen.dart';
import 'qibla_screen.dart';
import 'alarm_screen.dart';

class MainPrayerScreen extends StatefulWidget {
  final GlobalKey<ScaffoldState> scaffoldKey;
  const MainPrayerScreen({super.key, required this.scaffoldKey});

  @override
  State<MainPrayerScreen> createState() => _MainPrayerScreenState();
}

class _MainPrayerScreenState extends State<MainPrayerScreen> {
  late Timer _timer;
  DateTime _now = DateTime.now();
  DateTime _selectedDate = DateTime.now();

  @override
  void initState() {
    super.initState();
    _timer = Timer.periodic(const Duration(seconds: 1), (_) {
      if (mounted) {
        setState(() {
          _now = DateTime.now();
        });
      }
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
        if (index >= 5 && index <= 9 && h < 11) {
          h += 12;
        } else if (index == 10 && h < 12) {
          h += 12;
        }
        return h * 60 + m;
      }
    } catch (_) {}
    return 0;
  }

  int _findUpcomingIndex(List<String> timesList) {
    bool isToday = _selectedDate.year == _now.year &&
        _selectedDate.month == _now.month &&
        _selectedDate.day == _now.day;

    if (!isToday) return -1;

    int currentMinutes = _now.hour * 60 + _now.minute;
    for (int i = 0; i < timesList.length; i++) {
      int tMin = _timeStringToMinutes(timesList[i], i);
      if (tMin > currentMinutes) {
        return i;
      }
    }
    return 0;
  }

  Future<void> _pickDate() async {
    final picked = await showDatePicker(
      context: context,
      initialDate: _selectedDate,
      firstDate: DateTime(_now.year, 1, 1),
      lastDate: DateTime(_now.year, 12, 31),
      builder: (context, child) {
        final currentTheme = appThemes[activeThemeIndexNotifier.value];
        return Theme(
          data: Theme.of(context).copyWith(
            colorScheme: ColorScheme.fromSeed(
              seedColor: currentTheme.primary,
              primary: currentTheme.primary,
              surface: currentTheme.cardBackground,
            ),
          ),
          child: child!,
        );
      },
    );

    if (picked != null) {
      setState(() => _selectedDate = picked);
    }
  }

  @override
  Widget build(BuildContext context) {
    final currentTheme = appThemes[activeThemeIndexNotifier.value];
    final schedule = JsonPrayerDatabase.getScheduleForDate(_selectedDate);
    final headers = JsonPrayerDatabase.getHeaders();
    final monthNames = [
      '', 'জানুয়ারী', 'ফেব্রুয়ারী', 'মার্চ', 'এপ্রিল', 'মে', 'জুন',
      'জুলাই', 'আগষ্ট', 'সেপ্টেম্বর', 'অক্টোবর', 'নভেম্বর', 'ডিসেম্বর'
    ];

    final dateString =
        "${_toBengaliNumeral(_selectedDate.day.toString())} ই ${monthNames[_selectedDate.month]} ${_toBengaliNumeral(_selectedDate.year.toString())}";
    final weekdaysBn = ['সোমবার', 'মঙ্গলবার', 'বুধবার', 'বৃহস্পতিবার', 'শুক্রবার', 'শনিবার', 'রবিবার'];
    final currentDayBn = weekdaysBn[_selectedDate.weekday - 1];

    final bool isViewingToday = _selectedDate.year == _now.year &&
        _selectedDate.month == _now.month &&
        _selectedDate.day == _now.day;

    List<String> timesList = [];
    for (int i = 1; i < headers.length; i++) {
      timesList.add(schedule[headers[i]] ?? "00-00");
    }
    final int upcomingIndex = _findUpcomingIndex(timesList);

    return Scaffold(
      appBar: AppBar(
        toolbarHeight: 54,
        leading: IconButton(
          icon: Icon(Icons.menu_rounded, color: currentTheme.accent, size: 28),
          onPressed: () {
            widget.scaffoldKey.currentState?.openDrawer();
          },
        ),
        centerTitle: true,
        title: Container(
          padding: const EdgeInsets.symmetric(horizontal: 18, vertical: 6),
          decoration: BoxDecoration(
            gradient: LinearGradient(
              colors: [currentTheme.primary, currentTheme.secondary],
            ),
            borderRadius: BorderRadius.circular(20),
            border: Border.all(color: currentTheme.accent, width: 1.6),
            boxShadow: [
              BoxShadow(
                color: currentTheme.accent.withOpacity(0.35),
                blurRadius: 10,
                offset: const Offset(0, 2),
              )
            ],
          ),
          child: Row(
            mainAxisSize: MainAxisSize.min,
            children: [
              Icon(Icons.mosque_rounded, size: 18, color: currentTheme.accent),
              const SizedBox(width: 6),
              Text(
                'নামাজের ওয়াক্ত',
                style: TextStyle(
                  fontWeight: FontWeight.bold,
                  fontSize: 16.5,
                  color: Colors.white,
                  letterSpacing: 0.5,
                  shadows: [
                    Shadow(color: Colors.black.withOpacity(0.4), blurRadius: 4)
                  ],
                ),
              ),
            ],
          ),
        ),
        actions: [
          IconButton(
            icon: Icon(Icons.event_note_rounded, color: currentTheme.accent, size: 24),
            tooltip: "তারিখ বাছাই করুন",
            onPressed: _pickDate,
          ),
        ],
      ),
      body: SafeArea(
        child: Padding(
          padding: const EdgeInsets.symmetric(horizontal: 12.0, vertical: 4.0),
          child: Column(
            children: [
              // ---------------- ১. প্রিমিয়াম হেডার + অ্যানালগ ঘড়ি + তারিখ ----------------
              Container(
                width: double.infinity,
                padding: const EdgeInsets.symmetric(horizontal: 14, vertical: 10),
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
                  borderRadius: BorderRadius.circular(20),
                  border: Border.all(color: currentTheme.accent, width: 1.6),
                  boxShadow: [
                    BoxShadow(
                      color: currentTheme.primary.withOpacity(0.35),
                      blurRadius: 12,
                      offset: const Offset(0, 3),
                    )
                  ],
                ),
                child: Row(
                  children: [
                    Container(
                      width: 68,
                      height: 68,
                      decoration: BoxDecoration(
                        shape: BoxShape.circle,
                        color: Colors.black.withOpacity(0.28),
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
                    const SizedBox(width: 14),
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
                          const SizedBox(height: 4),
                          Row(
                            children: [
                              InkWell(
                                onTap: _pickDate,
                                borderRadius: BorderRadius.circular(8),
                                child: Container(
                                  padding: const EdgeInsets.symmetric(horizontal: 9, vertical: 3),
                                  decoration: BoxDecoration(
                                    color: Colors.black.withOpacity(0.25),
                                    borderRadius: BorderRadius.circular(8),
                                    border: Border.all(
                                      color: isViewingToday ? Colors.transparent : currentTheme.accent,
                                      width: 1,
                                    ),
                                  ),
                                  child: Row(
                                    mainAxisSize: MainAxisSize.min,
                                    children: [
                                      Text(
                                        "$currentDayBn 🌙 $dateString",
                                        style: const TextStyle(
                                          color: Colors.white,
                                          fontSize: 11.5,
                                          fontWeight: FontWeight.w700,
                                        ),
                                      ),
                                      const SizedBox(width: 4),
                                      Icon(Icons.arrow_drop_down, color: currentTheme.accent, size: 16),
                                    ],
                                  ),
                                ),
                              ),
                              if (!isViewingToday) ...[
                                const SizedBox(width: 6),
                                GestureDetector(
                                  onTap: () => setState(() => _selectedDate = DateTime.now()),
                                  child: Container(
                                    padding: const EdgeInsets.symmetric(horizontal: 8, vertical: 3),
                                    decoration: BoxDecoration(
                                      color: currentTheme.accent,
                                      borderRadius: BorderRadius.circular(6),
                                    ),
                                    child: const Text(
                                      "আজ",
                                      style: TextStyle(fontSize: 10.5, fontWeight: FontWeight.bold, color: Colors.black),
                                    ),
                                  ),
                                ),
                              ],
                            ],
                          ),
                        ],
                      ),
                    ),
                  ],
                ),
              ),

              const SizedBox(height: 8),

              // ---------------- ২. কুইক অ্যাকশন বাটনস (অ্যালার্ম / কিবলা / তসবিহ) ----------------
              Row(
                children: [
                  _buildQuickActionBtn(
                    icon: Icons.notifications_active_rounded,
                    label: "আজান অ্যালার্ম",
                    color: currentTheme.accent,
                    theme: currentTheme,
                    onTap: () => Navigator.push(
                      context,
                      MaterialPageRoute(builder: (c) => const AzanAlarmScreen()),
                    ),
                  ),
                  const SizedBox(width: 8),
                  _buildQuickActionBtn(
                    icon: Icons.explore_rounded,
                    label: "ক্বিবলা কম্পাস",
                    color: const Color(0xFF10B981),
                    theme: currentTheme,
                    onTap: () => Navigator.push(
                      context,
                      MaterialPageRoute(builder: (c) => const QiblaScreen()),
                    ),
                  ),
                  const SizedBox(width: 8),
                  _buildQuickActionBtn(
                    icon: Icons.fingerprint_rounded,
                    label: "ডিজিটাল তসবিহ",
                    color: const Color(0xFF38BDF8),
                    theme: currentTheme,
                    onTap: () => Navigator.push(
                      context,
                      MaterialPageRoute(builder: (c) => const TasbeehScreen()),
                    ),
                  ),
                ],
              ),

              const SizedBox(height: 8),

              // ---------------- ৩. কার্ড লেআউট (আসন্ন কার্ডে গ্লোয়িং বর্ডার) ----------------
              Expanded(
                child: LayoutBuilder(
                  builder: (context, constraints) {
                    final double availableHeight = constraints.maxHeight;
                    final double rowHeight = (availableHeight - 32) / 6;

                    Widget buildCard(int index, {double? width}) {
                      final headerName = headers[index + 1];
                      final time = schedule[headerName] ?? '--';
                      final bool isUpcoming = (index == upcomingIndex);

                      return Container(
                        width: width,
                        height: rowHeight,
                        padding: const EdgeInsets.symmetric(horizontal: 8, vertical: 3),
                        decoration: BoxDecoration(
                          color: currentTheme.cardBackground,
                          borderRadius: BorderRadius.circular(14),
                          border: Border.all(
                            color: isUpcoming ? currentTheme.accent : currentTheme.primary.withOpacity(0.25),
                            width: isUpcoming ? 2.5 : 1.0,
                          ),
                          boxShadow: [
                            BoxShadow(
                              color: isUpcoming
                                  ? currentTheme.accent.withOpacity(0.6)
                                  : (currentTheme.isDark ? Colors.black38 : Colors.black12),
                              blurRadius: isUpcoming ? 10 : 3,
                              spreadRadius: isUpcoming ? 1.5 : 0,
                              offset: const Offset(0, 2),
                            )
                          ],
                        ),
                        child: Stack(
                          children: [
                            Positioned(
                              left: 0,
                              top: 0,
                              child: Container(
                                width: 18,
                                height: 18,
                                alignment: Alignment.center,
                                decoration: BoxDecoration(
                                  shape: BoxShape.circle,
                                  color: isUpcoming
                                      ? currentTheme.accent.withOpacity(0.25)
                                      : currentTheme.primary.withOpacity(0.12),
                                ),
                                child: Text(
                                  _toBengaliNumeral('${index + 1}'),
                                  style: TextStyle(
                                    fontSize: 10,
                                    fontWeight: FontWeight.bold,
                                    color: isUpcoming ? currentTheme.accent : currentTheme.primary,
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
                                      color: currentTheme.isDark ? Colors.white70 : Colors.black87,
                                    ),
                                  ),
                                  const SizedBox(height: 1),
                                  Text(
                                    _toBengaliNumeral(time),
                                    style: TextStyle(
                                      fontSize: 16.5,
                                      fontWeight: FontWeight.w900,
                                      color: isUpcoming ? currentTheme.accent : currentTheme.primary,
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
                        for (int r = 0; r < 5; r++)
                          Row(
                            children: [
                              Expanded(child: buildCard(r * 2)),
                              const SizedBox(width: 8),
                              Expanded(child: buildCard(r * 2 + 1)),
                            ],
                          ),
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

              // ---------------- ৪. আকর্ষণীয় ডেভেলপার ফুটার ----------------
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

  Widget _buildQuickActionBtn({
    required IconData icon,
    required String label,
    required Color color,
    required AppThemeData theme,
    required VoidCallback onTap,
  }) {
    return Expanded(
      child: GestureDetector(
        onTap: onTap,
        child: Container(
          padding: const EdgeInsets.symmetric(vertical: 8, horizontal: 4),
          decoration: BoxDecoration(
            color: theme.cardBackground,
            borderRadius: BorderRadius.circular(12),
            border: Border.all(color: color.withOpacity(0.5), width: 1.2),
            boxShadow: [
              BoxShadow(
                color: color.withOpacity(0.15),
                blurRadius: 6,
                offset: const Offset(0, 2),
              ),
            ],
          ),
          child: Column(
            mainAxisSize: MainAxisSize.min,
            children: [
              Icon(icon, size: 20, color: color),
              const SizedBox(height: 3),
              Text(
                label,
                textAlign: TextAlign.center,
                style: TextStyle(
                  fontSize: 10.5,
                  fontWeight: FontWeight.bold,
                  color: theme.isDark ? Colors.white : Colors.black87,
                ),
              ),
            ],
          ),
        ),
      ),
    );
  }
}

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

    final hourAngle = ((dateTime.hour % 12 + dateTime.minute / 60) * 30 - 90) * pi / 180;
    final hourPaint = Paint()
      ..color = Colors.white
      ..strokeWidth = 2.2
      ..strokeCap = StrokeCap.round;
    canvas.drawLine(center, center + Offset(cos(hourAngle), sin(hourAngle)) * (radius * 0.42), hourPaint);

    final minAngle = ((dateTime.minute + dateTime.second / 60) * 6 - 90) * pi / 180;
    final minPaint = Paint()
      ..color = accentColor
      ..strokeWidth = 1.5
      ..strokeCap = StrokeCap.round;
    canvas.drawLine(center, center + Offset(cos(minAngle), sin(minAngle)) * (radius * 0.62), minPaint);

    final secAngle = (dateTime.second * 6 - 90) * pi / 180;
    final secPaint = Paint()
      ..color = Colors.redAccent
      ..strokeWidth = 1.0;
    canvas.drawLine(center, center + Offset(cos(secAngle), sin(secAngle)) * (radius * 0.72), secPaint);

    final centerDot = Paint()..color = accentColor;
    canvas.drawCircle(center, 2.0, centerDot);
  }

  @override
  bool shouldRepaint(covariant BengaliFullAnalogClockPainter oldDelegate) => true;
}
