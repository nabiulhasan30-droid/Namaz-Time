import 'package:flutter/material.dart';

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
