import 'package:flutter/material.dart';
import 'package:shared_preferences/shared_preferences.dart';
import 'package:fluttertoast/fluttertoast.dart';
import '../models/app_theme.dart';

class AzanAlarmScreen extends StatefulWidget {
  const AzanAlarmScreen({super.key});

  @override
  State<AzanAlarmScreen> createState() => _AzanAlarmScreenState();
}

class _AzanAlarmScreenState extends State<AzanAlarmScreen> {
  // নামাজের ওয়াক্তসমূহ ও তাদের অ্যালার্ম সেটিংস
  final List<Map<String, dynamic>> _prayers = [
    {'name': 'ফজর (Fajr)', 'key': 'fajr_alarm', 'sound': 'মক্কা আজান', 'enabled': true},
    {'name': 'জোহর (Dhuhr)', 'key': 'dhuhr_alarm', 'sound': 'মদিনা আজান', 'enabled': true},
    {'name': 'আসর (Asr)', 'key': 'asr_alarm', 'sound': 'মদিনা আজান', 'enabled': true},
    {'name': 'মাগরিব (Maghrib)', 'key': 'maghrib_alarm', 'sound': 'আল-আকসা আজান', 'enabled': true},
    {'name': 'ইশা (Isha)', 'key': 'isha_alarm', 'sound': 'মক্কা আজান', 'enabled': true},
    {'name': 'তাহাজ্জুদ (Tahajjud)', 'key': 'tahajjud_alarm', 'sound': 'মৃদু সুর', 'enabled': false},
    {'name': 'সেহরী শেষ সতর্কবার্তা', 'key': 'sehri_alarm', 'sound': 'বিপ অ্যালার্ম', 'enabled': true},
    {'name': 'ইফতার মুহূর্ত সতর্কবার্তা', 'key': 'iftar_alarm', 'sound': 'তাকবীর ধ্বনি', 'enabled': true},
  ];

  int _earlyWarningMinutes = 5;

  @override
  void initState() {
    super.initState();
    _loadSettings();
  }

  Future<void> _loadSettings() async {
    final prefs = await SharedPreferences.getInstance();
    setState(() {
      _earlyWarningMinutes = prefs.getInt('early_warning_min') ?? 5;
      for (var prayer in _prayers) {
        prayer['enabled'] = prefs.getBool(prayer['key']) ?? prayer['enabled'];
        prayer['sound'] = prefs.getString('${prayer['key']}_sound') ?? prayer['sound'];
      }
    });
  }

  Future<void> _savePrayerSetting(String key, bool val) async {
    final prefs = await SharedPreferences.getInstance();
    await prefs.setBool(key, val);
  }

  Future<void> _saveSoundSetting(String key, String sound) async {
    final prefs = await SharedPreferences.getInstance();
    await prefs.setString('${key}_sound', sound);
  }

  Future<void> _saveEarlyMinutes(int minutes) async {
    final prefs = await SharedPreferences.getInstance();
    await prefs.setInt('early_warning_min', minutes);
  }

  void _showSoundPicker(int index) {
    final currentTheme = appThemes[activeThemeIndexNotifier.value];
    final sounds = ['মক্কা আজান', 'মদিনা আজান', 'আল-আকসা আজান', 'মিশরীয় কারী আজান', 'বিপ অ্যালার্ম', 'মৃদু সুর', 'তাকবীর ধ্বনি'];

    showModalBottomSheet(
      context: context,
      backgroundColor: currentTheme.cardBackground,
      shape: const RoundedRectangleBorder(borderRadius: BorderRadius.vertical(top: Radius.circular(20))),
      builder: (ctx) => Container(
        padding: const EdgeInsets.all(16),
        child: Column(
          mainAxisSize: MainAxisSize.min,
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Text(
              "আজান / অ্যালার্ম টোন নির্ধারণ",
              style: TextStyle(
                fontSize: 16,
                fontWeight: FontWeight.bold,
                color: currentTheme.isDark ? Colors.white : currentTheme.primary,
              ),
            ),
            const SizedBox(height: 12),
            ListView.builder(
              shrinkWrap: true,
              itemCount: sounds.length,
              itemBuilder: (ctx, sIdx) {
                final isSelected = _prayers[index]['sound'] == sounds[sIdx];
                return ListTile(
                  leading: Icon(
                    Icons.audiotrack_rounded,
                    color: isSelected ? currentTheme.accent : Colors.grey,
                  ),
                  title: Text(
                    sounds[sIdx],
                    style: TextStyle(
                      fontWeight: isSelected ? FontWeight.bold : FontWeight.normal,
                      color: isSelected ? currentTheme.accent : (currentTheme.isDark ? Colors.white : Colors.black87),
                    ),
                  ),
                  trailing: isSelected ? Icon(Icons.check, color: currentTheme.accent) : null,
                  onTap: () {
                    setState(() => _prayers[index]['sound'] = sounds[sIdx]);
                    _saveSoundSetting(_prayers[index]['key'], sounds[sIdx]);
                    Navigator.pop(ctx);
                    Fluttertoast.showToast(msg: "টোন সেট করা হয়েছে: ${sounds[sIdx]}");
                  },
                );
              },
            ),
          ],
        ),
      ),
    );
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
      backgroundColor: currentTheme.scaffoldBackground,
      appBar: AppBar(
        title: Text(
          "অ্যালার্ম ও আজান নোটিফিকেশন",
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
        child: ListView(
          padding: const EdgeInsets.symmetric(horizontal: 16, vertical: 10),
          children: [
            // ---------------- শীর্ষ ব্যানার কার্ড ----------------
            Container(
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
              child: Row(
                children: [
                  Container(
                    padding: const EdgeInsets.all(12),
                    decoration: BoxDecoration(
                      color: currentTheme.accent.withOpacity(0.2),
                      shape: BoxShape.circle,
                    ),
                    child: Icon(Icons.notifications_active_rounded, color: currentTheme.accent, size: 28),
                  ),
                  const SizedBox(width: 14),
                  Expanded(
                    child: Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        const Text(
                          "ওয়াক্ত মতো আজান নোটিফিকেশন",
                          style: TextStyle(
                            color: Colors.white,
                            fontSize: 15,
                            fontWeight: FontWeight.bold,
                          ),
                        ),
                        const SizedBox(height: 3),
                        Text(
                          "প্রতিটি ওয়াক্ত শুরু হওয়ার সাথে সাথে সুমধুর আজান ও নোটিফিকেশন অ্যালার্ট পাবেন।",
                          style: TextStyle(
                            color: Colors.white.withOpacity(0.85),
                            fontSize: 11.5,
                          ),
                        ),
                      ],
                    ),
                  ),
                ],
              ),
            ),

            const SizedBox(height: 18),

            // ---------------- অগ্রিম সতর্কতা অপশন ----------------
            Container(
              padding: const EdgeInsets.symmetric(horizontal: 16, vertical: 12),
              decoration: BoxDecoration(
                color: currentTheme.cardBackground,
                borderRadius: BorderRadius.circular(16),
                border: Border.all(color: currentTheme.primary.withOpacity(0.25)),
              ),
              child: Row(
                mainAxisAlignment: MainAxisAlignment.spaceBetween,
                children: [
                  Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      Text(
                        "ওয়াক্তের পূর্বে সতর্কবার্তা",
                        style: TextStyle(
                          fontWeight: FontWeight.bold,
                          fontSize: 14,
                          color: currentTheme.isDark ? Colors.white : Colors.black87,
                        ),
                      ),
                      Text(
                        "ওয়াক্ত শুরু হবার ${_toBengaliNumeral(_earlyWarningMinutes.toString())} মিনিট আগে রিমাইন্ডার",
                        style: TextStyle(
                          fontSize: 11.5,
                          color: currentTheme.accent,
                        ),
                      ),
                    ],
                  ),
                  DropdownButton<int>(
                    value: _earlyWarningMinutes,
                    dropdownColor: currentTheme.cardBackground,
                    underline: const SizedBox(),
                    items: [0, 5, 10, 15]
                        .map((m) => DropdownMenuItem<int>(
                              value: m,
                              child: Text(
                                m == 0 ? "বন্ধ" : "${_toBengaliNumeral(m.toString())} মিনিট",
                                style: TextStyle(
                                  fontWeight: FontWeight.bold,
                                  color: currentTheme.isDark ? Colors.white : Colors.black87,
                                ),
                              ),
                            ))
                        .toList(),
                    onChanged: (val) {
                      if (val != null) {
                        setState(() => _earlyWarningMinutes = val);
                        _saveEarlyMinutes(val);
                      }
                    },
                  ),
                ],
              ),
            ),

            const SizedBox(height: 16),

            Padding(
              padding: const EdgeInsets.only(left: 4, bottom: 8),
              child: Text(
                "ওয়াক্ত ভিত্তিক আজান সেটিংস:",
                style: TextStyle(
                  fontSize: 13,
                  fontWeight: FontWeight.bold,
                  color: currentTheme.accent,
                  letterSpacing: 0.5,
                ),
              ),
            ),

            // ---------------- প্রতিটি নামাজের লিস্ট ----------------
            ...List.generate(_prayers.length, (index) {
              final prayer = _prayers[index];
              final bool isEnabled = prayer['enabled'] == true;

              return Container(
                margin: const EdgeInsets.only(bottom: 10),
                decoration: BoxDecoration(
                  color: currentTheme.cardBackground,
                  borderRadius: BorderRadius.circular(16),
                  border: Border.all(
                    color: isEnabled ? currentTheme.primary.withOpacity(0.35) : Colors.black12,
                    width: isEnabled ? 1.5 : 1.0,
                  ),
                  boxShadow: [
                    BoxShadow(
                      color: currentTheme.isDark ? Colors.black26 : Colors.black12,
                      blurRadius: 4,
                      offset: const Offset(0, 1),
                    )
                  ],
                ),
                child: ListTile(
                  contentPadding: const EdgeInsets.symmetric(horizontal: 16, vertical: 4),
                  leading: Container(
                    padding: const EdgeInsets.all(8),
                    decoration: BoxDecoration(
                      color: isEnabled ? currentTheme.primary.withOpacity(0.15) : Colors.grey.withOpacity(0.1),
                      shape: BoxShape.circle,
                    ),
                    child: Icon(
                      isEnabled ? Icons.alarm_on_rounded : Icons.alarm_off_rounded,
                      color: isEnabled ? currentTheme.accent : Colors.grey,
                      size: 22,
                    ),
                  ),
                  title: Text(
                    prayer['name'],
                    style: TextStyle(
                      fontWeight: FontWeight.bold,
                      fontSize: 14,
                      color: currentTheme.isDark ? Colors.white : Colors.black87,
                    ),
                  ),
                  subtitle: GestureDetector(
                    onTap: isEnabled ? () => _showSoundPicker(index) : null,
                    child: Row(
                      mainAxisSize: MainAxisSize.min,
                      children: [
                        Icon(Icons.music_note_rounded, size: 13, color: isEnabled ? currentTheme.accent : Colors.grey),
                        const SizedBox(width: 4),
                        Text(
                          prayer['sound'],
                          style: TextStyle(
                            fontSize: 11.5,
                            color: isEnabled ? currentTheme.accent : Colors.grey,
                            decoration: isEnabled ? TextDecoration.underline : null,
                          ),
                        ),
                      ],
                    ),
                  ),
                  trailing: Switch(
                    value: isEnabled,
                    activeColor: currentTheme.accent,
                    activeTrackColor: currentTheme.primary.withOpacity(0.4),
                    onChanged: (val) {
                      setState(() => prayer['enabled'] = val);
                      _savePrayerSetting(prayer['key'], val);
                      Fluttertoast.showToast(
                        msg: val ? "${prayer['name']} আজান চালু হয়েছে" : "${prayer['name']} আজান বন্ধ হয়েছে",
                        backgroundColor: val ? currentTheme.primary : Colors.grey,
                      );
                    },
                  ),
                ),
              );
            }),
          ],
        ),
      ),
    );
  }
}
