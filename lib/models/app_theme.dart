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
    name: "১. রয়্যাল এমারেল্ড (Royal Emerald)",
    primary: Color(0xFF064E3B),
    secondary: Color(0xFF047857),
    accent: Color(0xFFF59E0B),
    cardBackground: Colors.white,
    scaffoldBackground: Color(0xFFF0FDF4),
  ),
  const AppThemeData(
    name: "২. ডিপ ওনিক্স নিয়ন (Deep Onyx Neon)",
    primary: Color(0xFF0F172A),
    secondary: Color(0xFF1E293B),
    accent: Color(0xFF10B981),
    cardBackground: Color(0xFF1E293B),
    scaffoldBackground: Color(0xFF090D16),
    isDark: true,
  ),
  const AppThemeData(
    name: "৩. মদিনা গোল্ডেন ক্যালিগ্রাফি (Medina Gold)",
    primary: Color(0xFF78350F),
    secondary: Color(0xFFB45309),
    accent: Color(0xFFFBBF24),
    cardBackground: Colors.white,
    scaffoldBackground: Color(0xFFFFFBEB),
  ),
  const AppThemeData(
    name: "৪. মিডনাইট ওশেন ব্লু (Midnight Ocean)",
    primary: Color(0xFF0C4A6E),
    secondary: Color(0xFF0284C7),
    accent: Color(0xFF38BDF8),
    cardBackground: Color(0xFF152238),
    scaffoldBackground: Color(0xFF070E1A),
    isDark: true,
  ),
  const AppThemeData(
    name: "৫. পার্পল গ্যালাক্সি (Purple Galaxy)",
    primary: Color(0xFF4C1D95),
    secondary: Color(0xFF6D28D9),
    accent: Color(0xFFF472B6),
    cardBackground: Color(0xFF23143D),
    scaffoldBackground: Color(0xFF0F071D),
    isDark: true,
  ),
  const AppThemeData(
    name: "৬. টার্কিশ টিল (Turkish Turquoise)",
    primary: Color(0xFF115E59),
    secondary: Color(0xFF0D9488),
    accent: Color(0xFF2DD4BF),
    cardBackground: Colors.white,
    scaffoldBackground: Color(0xFFF0FDFA),
  ),
  const AppThemeData(
    name: "৭. রোজ ডন রুবি (Rose Dawn Ruby)",
    primary: Color(0xFF831843),
    secondary: Color(0xFFBE185D),
    accent: Color(0xFFFB7185),
    cardBackground: Colors.white,
    scaffoldBackground: Color(0xFFFFF1F2),
  ),
  const AppThemeData(
    name: "৮. সানসেট অ্যাম্বার (Sunset Amber)",
    primary: Color(0xFF7C2D12),
    secondary: Color(0xFFC2410C),
    accent: Color(0xFFFB923C),
    cardBackground: Colors.white,
    scaffoldBackground: Color(0xFFFFF7ED),
  ),
  const AppThemeData(
    name: "৯. পিচ ব্ল্যাক অ্যামোলেড (Pitch AMOLED)",
    primary: Color(0xFF000000),
    secondary: Color(0xFF1C1C1E),
    accent: Color(0xFFD4AF37),
    cardBackground: Color(0xFF121212),
    scaffoldBackground: Color(0xFF000000),
    isDark: true,
  ),
  const AppThemeData(
    name: "১০. ইসলামিক সাফায়ার (Islamic Sapphire)",
    primary: Color(0xFF1E3A8A),
    secondary: Color(0xFF2563EB),
    accent: Color(0xFFEAB308),
    cardBackground: Colors.white,
    scaffoldBackground: Color(0xFFEFF6FF),
  ),
];

ValueNotifier<int> activeThemeIndexNotifier = ValueNotifier<int>(0);
