import 'dart:math';
import 'package:flutter/material.dart';
import 'package:flutter/services.dart';
import '../models/app_theme.dart';

class QiblaScreen extends StatefulWidget {
  const QiblaScreen({super.key});

  @override
  State<QiblaScreen> createState() => _QiblaScreenState();
}

class _QiblaScreenState extends State<QiblaScreen> with SingleTickerProviderStateMixin {
  // কলকাতার জন্য কিবলা দিক প্রায় 280° (পশ্চিম-উত্তর-পশ্চিম)
  // মক্কা শরীফের ভৌগোলিক স্থানাঙ্ক: ২১.৪২২৫° উত্তর, ৩৯.৮২৬২° পূর্ব
  // কলকাতা স্থানাঙ্ক: ২২.৫৭২৬° উত্তর, ৮৮.৩৬৩৯° পূর্ব
  static const double _meccaLatitude = 21.4225;
  static const double _meccaLongitude = 39.8262;
  static const double _defaultUserLat = 22.5726;
  static const double _defaultUserLng = 88.3639;

  double _userHeading = 0.0;
  double _qiblaBearing = 280.0;
  late AnimationController _compassAnimCtrl;

  @override
  void initState() {
    super.initState();
    _compassAnimCtrl = AnimationController(
      vsync: this,
      duration: const Duration(seconds: 2),
    )..repeat(reverse: true);
    _calculateQiblaBearing(_defaultUserLat, _defaultUserLng);
  }

  void _calculateQiblaBearing(double lat, double lng) {
    final double phiK = _meccaLatitude * (pi / 180.0);
    final double lambdaK = _meccaLongitude * (pi / 180.0);
    final double phi = lat * (pi / 180.0);
    final double lambda = lng * (pi / 180.0);

    final double deltaLambda = lambdaK - lambda;
    final double y = sin(deltaLambda);
    final double x = cos(phi) * tan(phiK) - sin(phi) * cos(deltaLambda);
    double bearing = atan2(y, x) * (180.0 / pi);
    bearing = (bearing + 360.0) % 360.0;
    setState(() => _qiblaBearing = bearing);
  }

  @override
  void dispose() {
    _compassAnimCtrl.dispose();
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

  @override
  Widget build(BuildContext context) {
    final currentTheme = appThemes[activeThemeIndexNotifier.value];
    final double relativeQiblaAngle = (_qiblaBearing - _userHeading + 360.0) % 360.0;
    final bool isAligned = (relativeQiblaAngle < 5 || relativeQiblaAngle > 355);

    return Scaffold(
      backgroundColor: currentTheme.scaffoldBackground,
      appBar: AppBar(
        title: Text(
          "কিবলা কম্পাস",
          style: TextStyle(
            fontWeight: FontWeight.bold,
            color: currentTheme.isDark ? Colors.white : Colors.black87,
          ),
        ),
        centerTitle: true,
        backgroundColor: Colors.transparent,
        elevation: 0,
      ),
      body: SafeArea(
        child: SingleChildScrollView(
          padding: const EdgeInsets.symmetric(horizontal: 20, vertical: 12),
          child: Column(
            children: [
              // ---------------- কিবলা তথ্য কার্ড ----------------
              Container(
                width: double.infinity,
                padding: const EdgeInsets.all(16),
                decoration: BoxDecoration(
                  gradient: LinearGradient(
                    colors: [currentTheme.primary, currentTheme.secondary],
                    begin: Alignment.topLeft,
                    end: Alignment.bottomRight,
                  ),
                  borderRadius: BorderRadius.circular(20),
                  border: Border.all(color: currentTheme.accent.withOpacity(0.6), width: 1.5),
                  boxShadow: [
                    BoxShadow(
                      color: currentTheme.primary.withOpacity(0.35),
                      blurRadius: 10,
                      offset: const Offset(0, 3),
                    ),
                  ],
                ),
                child: Column(
                  children: [
                    Row(
                      mainAxisAlignment: MainAxisAlignment.center,
                      children: [
                        Icon(Icons.explore_rounded, color: currentTheme.accent, size: 24),
                        const SizedBox(width: 8),
                        Text(
                          "ক্বিবলার সঠিক দিক (কলকাতা ও পার্শ্ববর্তী অঞ্চল)",
                          style: TextStyle(
                            color: currentTheme.accent,
                            fontSize: 13.5,
                            fontWeight: FontWeight.bold,
                          ),
                        ),
                      ],
                    ),
                    const SizedBox(height: 6),
                    Text(
                      "উত্তর দিক থেকে প্রায় ${_toBengaliNumeral(_qiblaBearing.toStringAsFixed(1))}° কোণে পশ্চিম দিকে কাবা শরীফ অবস্থিত।",
                      textAlign: TextAlign.center,
                      style: TextStyle(
                        color: Colors.white.withOpacity(0.9),
                        fontSize: 12,
                      ),
                    ),
                  ],
                ),
              ),

              const SizedBox(height: 30),

              // ---------------- কম্পাস ইন্টারফেস ----------------
              Center(
                child: Container(
                  width: 290,
                  height: 290,
                  decoration: BoxDecoration(
                    shape: BoxShape.circle,
                    color: currentTheme.cardBackground,
                    border: Border.all(
                      color: isAligned ? currentTheme.accent : currentTheme.primary.withOpacity(0.4),
                      width: isAligned ? 4 : 2.5,
                    ),
                    boxShadow: [
                      BoxShadow(
                        color: (isAligned ? currentTheme.accent : currentTheme.primary).withOpacity(0.3),
                        blurRadius: 20,
                        spreadRadius: 2,
                        offset: const Offset(0, 4),
                      ),
                    ],
                  ),
                  child: Stack(
                    alignment: Alignment.center,
                    children: [
                      // কম্পাস ডায়াল
                      CustomPaint(
                        size: const Size(270, 270),
                        painter: CompassDialPainter(
                          theme: currentTheme,
                          qiblaBearing: _qiblaBearing,
                        ),
                      ),
                      // কাবার আইকন
                      Transform.rotate(
                        angle: (_qiblaBearing * pi / 180.0),
                        child: Align(
                          alignment: Alignment.topCenter,
                          child: Padding(
                            padding: const EdgeInsets.only(top: 22.0),
                            child: Container(
                              padding: const EdgeInsets.all(4),
                              decoration: BoxDecoration(
                                color: currentTheme.accent,
                                shape: BoxShape.circle,
                                boxShadow: [
                                  BoxShadow(
                                    color: currentTheme.accent.withOpacity(0.6),
                                    blurRadius: 8,
                                  ),
                                ],
                              ),
                              child: const Icon(Icons.mosque_rounded, size: 22, color: Colors.black),
                            ),
                          ),
                        ),
                      ),
                      // কম্পাস সুই (কিবলামুখী নির্দেশক)
                      Transform.rotate(
                        angle: (_qiblaBearing * pi / 180.0),
                        child: Column(
                          mainAxisAlignment: MainAxisAlignment.center,
                          children: [
                            Container(
                              width: 6,
                              height: 80,
                              decoration: BoxDecoration(
                                gradient: LinearGradient(
                                  colors: [currentTheme.accent, Colors.transparent],
                                  begin: Alignment.topCenter,
                                  end: Alignment.bottomCenter,
                                ),
                                borderRadius: BorderRadius.circular(3),
                              ),
                            ),
                            Container(
                              width: 14,
                              height: 14,
                              decoration: BoxDecoration(
                                color: currentTheme.accent,
                                shape: BoxShape.circle,
                                border: Border.all(color: Colors.white, width: 2),
                              ),
                            ),
                            Container(
                              width: 4,
                              height: 60,
                              decoration: BoxDecoration(
                                color: Colors.grey.withOpacity(0.35),
                                borderRadius: BorderRadius.circular(2),
                              ),
                            ),
                          ],
                        ),
                      ),
                    ],
                  ),
                ),
              ),

              const SizedBox(height: 30),

              // ---------------- দিক নির্দেশক স্ট্যাটাস ----------------
              Container(
                padding: const EdgeInsets.symmetric(horizontal: 20, vertical: 12),
                decoration: BoxDecoration(
                  color: currentTheme.cardBackground,
                  borderRadius: BorderRadius.circular(16),
                  border: Border.all(
                    color: currentTheme.accent.withOpacity(0.5),
                  ),
                ),
                child: Row(
                  mainAxisAlignment: MainAxisAlignment.center,
                  children: [
                    Icon(
                      Icons.navigation_rounded,
                      color: currentTheme.accent,
                      size: 20,
                    ),
                    const SizedBox(width: 8),
                    Text(
                      "কিবলার কোণ: ${_toBengaliNumeral(_qiblaBearing.toStringAsFixed(1))}° WNW",
                      style: TextStyle(
                        fontSize: 14,
                        fontWeight: FontWeight.bold,
                        color: currentTheme.isDark ? Colors.white : currentTheme.primary,
                      ),
                    ),
                  ],
                ),
              ),

              const SizedBox(height: 12),
              Text(
                "টিপস: সঠিক ফলাফলের জন্য আপনার ফোনকে সমান সমতল স্থানে রাখুন এবং ধাতব বস্তু থেকে দূরে রাখুন।",
                textAlign: TextAlign.center,
                style: TextStyle(
                  fontSize: 11,
                  color: currentTheme.isDark ? Colors.white60 : Colors.black54,
                ),
              ),
            ],
          ),
        ),
      ),
    );
  }
}

class CompassDialPainter extends CustomPainter {
  final AppThemeData theme;
  final double qiblaBearing;

  CompassDialPainter({required this.theme, required this.qiblaBearing});

  @override
  void paint(Canvas canvas, Size size) {
    final center = Offset(size.width / 2, size.height / 2);
    final radius = size.width / 2;

    final paintTick = Paint()
      ..color = theme.isDark ? Colors.white30 : Colors.black26
      ..strokeWidth = 1.2;

    final paintTickMajor = Paint()
      ..color = theme.accent
      ..strokeWidth = 2.0;

    for (int i = 0; i < 360; i += 15) {
      final double rad = i * pi / 180.0;
      final bool isMajor = (i % 90 == 0);
      final double tickLen = isMajor ? 12 : 6;

      final p1 = Offset(
        center.dx + (radius - 10) * cos(rad),
        center.dy + (radius - 10) * sin(rad),
      );
      final p2 = Offset(
        center.dx + (radius - 10 - tickLen) * cos(rad),
        center.dy + (radius - 10 - tickLen) * sin(rad),
      );
      canvas.drawLine(p1, p2, isMajor ? paintTickMajor : paintTick);
    }

    // ৪টি প্রধান দিক (N, E, S, W)
    final directions = [
      {'label': 'N (উ)', 'deg': 270},
      {'label': 'E (পূ)', 'deg': 0},
      {'label': 'S (দ)', 'deg': 90},
      {'label': 'W (প)', 'deg': 180},
    ];

    for (var d in directions) {
      final double rad = (d['deg'] as int) * pi / 180.0;
      final textPos = Offset(
        center.dx + (radius - 32) * cos(rad),
        center.dy + (radius - 32) * sin(rad),
      );

      final tp = TextPainter(
        text: TextSpan(
          text: d['label'] as String,
          style: TextStyle(
            color: (d['deg'] == 270) ? Colors.redAccent : (theme.isDark ? Colors.white70 : Colors.black87),
            fontSize: 10.5,
            fontWeight: FontWeight.bold,
          ),
        ),
        textDirection: TextDirection.ltr,
      )..layout();

      tp.paint(canvas, textPos - Offset(tp.width / 2, tp.height / 2));
    }
  }

  @override
  bool shouldRepaint(covariant CustomPainter oldDelegate) => false;
}
