import 'package:flutter/material.dart';
import 'package:flutter/services.dart';
import 'package:shared_preferences/shared_preferences.dart';
import '../models/app_theme.dart';

class TasbeehScreen extends StatefulWidget {
  const TasbeehScreen({super.key});

  @override
  State<TasbeehScreen> createState() => _TasbeehScreenState();
}

class _TasbeehScreenState extends State<TasbeehScreen> with SingleTickerProviderStateMixin {
  int _counter = 0;
  int _target = 33;
  int _totalCount = 0;
  int _selectedZikrIndex = 0;
  bool _vibrationEnabled = true;

  late AnimationController _pulseController;
  late Animation<double> _pulseAnimation;

  final List<Map<String, String>> _zikrs = [
    {
      'arabic': 'سُبْحَانَ اللَّهِ',
      'bangla': 'সুবহানাল্লাহ',
      'meaning': 'আল্লাহ পবিত্র ও মহিমান্বিত',
    },
    {
      'arabic': 'الْحَمْدُ لِلَّهِ',
      'bangla': 'আলহামদুলিল্লাহ',
      'meaning': 'সমস্ত প্রশংসা আল্লাহর জন্য',
    },
    {
      'arabic': 'اللَّهُ أَكْبَرُ',
      'bangla': 'আল্লাহু আকবার',
      'meaning': 'আল্লাহ মহান',
    },
    {
      'arabic': 'لَا إِلٰهَ إِلَّا اللَّهُ',
      'bangla': 'লা ইলাহা ইল্লাল্লাহ',
      'meaning': 'আল্লাহ ছাড়া কোনো উপাস্য নেই',
    },
    {
      'arabic': 'أَسْتَغْفِرُ اللَّهَ',
      'bangla': 'আস্তাগফিরুল্লাহ',
      'meaning': 'আমি আল্লাহর কাছে ক্ষমা চাই',
    },
    {
      'arabic': 'اللَّهُمَّ صَلِّ عَلَىٰ مُحَمَّدٍ',
      'bangla': 'দুরূদ শরীফ',
      'meaning': 'হে আল্লাহ, মুহাম্মদ (সা.)-এর ওপর রহমত বর্ষণ করুন',
    },
  ];

  @override
  void initState() {
    super.initState();
    _pulseController = AnimationController(
      vsync: this,
      duration: const Duration(milliseconds: 150),
    );
    _pulseAnimation = Tween<double>(begin: 1.0, end: 0.94).animate(
      CurvedAnimation(parent: _pulseController, curve: Curves.easeInOut),
    );
    _loadState();
  }

  Future<void> _loadState() async {
    final prefs = await SharedPreferences.getInstance();
    setState(() {
      _counter = prefs.getInt('tasbeeh_counter') ?? 0;
      _target = prefs.getInt('tasbeeh_target') ?? 33;
      _totalCount = prefs.getInt('tasbeeh_total') ?? 0;
      _selectedZikrIndex = prefs.getInt('tasbeeh_zikr_idx') ?? 0;
      _vibrationEnabled = prefs.getBool('tasbeeh_vibe') ?? true;
    });
  }

  Future<void> _saveState() async {
    final prefs = await SharedPreferences.getInstance();
    await prefs.setInt('tasbeeh_counter', _counter);
    await prefs.setInt('tasbeeh_target', _target);
    await prefs.setInt('tasbeeh_total', _totalCount);
    await prefs.setInt('tasbeeh_zikr_idx', _selectedZikrIndex);
    await prefs.setBool('tasbeeh_vibe', _vibrationEnabled);
  }

  @override
  void dispose() {
    _pulseController.dispose();
    super.dispose();
  }

  void _increment() {
    _pulseController.forward().then((_) => _pulseController.reverse());
    if (_vibrationEnabled) {
      HapticFeedback.lightImpact();
    }
    setState(() {
      _counter++;
      _totalCount++;
      if (_target > 0 && _counter >= _target) {
        if (_vibrationEnabled) {
          HapticFeedback.heavyImpact();
        }
        _counter = 0;
      }
    });
    _saveState();
  }

  void _reset() {
    showDialog(
      context: context,
      builder: (ctx) {
        final currentTheme = appThemes[activeThemeIndexNotifier.value];
        return AlertDialog(
          backgroundColor: currentTheme.cardBackground,
          shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(20)),
          title: Text(
            "কাউন্টার রিসেট",
            style: TextStyle(
              fontWeight: FontWeight.bold,
              color: currentTheme.isDark ? Colors.white : currentTheme.primary,
            ),
          ),
          content: Text(
            "আপনি কি বর্তমান গণনা শূন্য (০) করতে চান?",
            style: TextStyle(color: currentTheme.isDark ? Colors.white70 : Colors.black87),
          ),
          actions: [
            TextButton(
              onPressed: () => Navigator.pop(ctx),
              child: const Text("না"),
            ),
            ElevatedButton(
              style: ElevatedButton.styleFrom(
                backgroundColor: currentTheme.primary,
                foregroundColor: Colors.white,
                shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(12)),
              ),
              onPressed: () {
                setState(() => _counter = 0);
                _saveState();
                Navigator.pop(ctx);
              },
              child: const Text("হ্যাঁ, রিসেট"),
            ),
          ],
        );
      },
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
    final activeZikr = _zikrs[_selectedZikrIndex];
    final progress = _target > 0 ? (_counter / _target).clamp(0.0, 1.0) : 0.0;

    return Scaffold(
      backgroundColor: currentTheme.scaffoldBackground,
      appBar: AppBar(
        title: Text(
          "ডিজিটাল তসবিহ",
          style: TextStyle(
            fontWeight: FontWeight.bold,
            color: currentTheme.isDark ? Colors.white : Colors.black87,
          ),
        ),
        centerTitle: true,
        backgroundColor: Colors.transparent,
        elevation: 0,
        actions: [
          IconButton(
            icon: Icon(
              _vibrationEnabled ? Icons.vibration_rounded : Icons.phone_android_rounded,
              color: _vibrationEnabled ? currentTheme.accent : Colors.grey,
            ),
            tooltip: "ভাইব্রেশন অন/অফ",
            onPressed: () {
              setState(() => _vibrationEnabled = !_vibrationEnabled);
              _saveState();
            },
          ),
          IconButton(
            icon: Icon(Icons.refresh_rounded, color: currentTheme.accent),
            tooltip: "কাউন্টার রিসেট",
            onPressed: _reset,
          ),
        ],
      ),
      body: SafeArea(
        child: SingleChildScrollView(
          padding: const EdgeInsets.symmetric(horizontal: 20, vertical: 12),
          child: Column(
            children: [
              // ---------------- জিকর সিলেকশন কার্ড ----------------
              Container(
                width: double.infinity,
                padding: const EdgeInsets.all(18),
                decoration: BoxDecoration(
                  gradient: LinearGradient(
                    colors: [currentTheme.primary, currentTheme.secondary],
                    begin: Alignment.topLeft,
                    end: Alignment.bottomRight,
                  ),
                  borderRadius: BorderRadius.circular(24),
                  border: Border.all(color: currentTheme.accent.withOpacity(0.6), width: 1.5),
                  boxShadow: [
                    BoxShadow(
                      color: currentTheme.primary.withOpacity(0.35),
                      blurRadius: 12,
                      offset: const Offset(0, 4),
                    )
                  ],
                ),
                child: Column(
                  children: [
                    Text(
                      activeZikr['arabic']!,
                      style: const TextStyle(
                        fontFamily: 'serif',
                        fontSize: 28,
                        fontWeight: FontWeight.bold,
                        color: Colors.white,
                        letterSpacing: 1.2,
                      ),
                      textAlign: TextAlign.center,
                    ),
                    const SizedBox(height: 8),
                    Text(
                      activeZikr['bangla']!,
                      style: TextStyle(
                        fontSize: 18,
                        fontWeight: FontWeight.bold,
                        color: currentTheme.accent,
                      ),
                    ),
                    const SizedBox(height: 4),
                    Text(
                      activeZikr['meaning']!,
                      style: TextStyle(
                        fontSize: 12.5,
                        color: Colors.white.withOpacity(0.85),
                      ),
                      textAlign: TextAlign.center,
                    ),
                    const SizedBox(height: 12),
                    OutlinedButton.icon(
                      style: OutlinedButton.styleFrom(
                        foregroundColor: Colors.white,
                        side: BorderSide(color: currentTheme.accent),
                        shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(16)),
                        padding: const EdgeInsets.symmetric(horizontal: 14, vertical: 8),
                      ),
                      icon: const Icon(Icons.swap_horiz_rounded, size: 18),
                      label: const Text("অন্যান্য জিকর সিলেক্ট করুন", style: TextStyle(fontSize: 12)),
                      onPressed: () {
                        showModalBottomSheet(
                          context: context,
                          backgroundColor: currentTheme.cardBackground,
                          shape: const RoundedRectangleBorder(
                            borderRadius: BorderRadius.vertical(top: Radius.circular(24)),
                          ),
                          builder: (ctx) => Container(
                            padding: const EdgeInsets.all(16),
                            child: ListView.separated(
                              shrinkWrap: true,
                              itemCount: _zikrs.length,
                              separatorBuilder: (_, __) => const Divider(height: 1),
                              itemBuilder: (ctx, idx) => ListTile(
                                shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(12)),
                                selected: _selectedZikrIndex == idx,
                                selectedTileColor: currentTheme.primary.withOpacity(0.15),
                                title: Text(
                                  _zikrs[idx]['bangla']!,
                                  style: TextStyle(
                                    fontWeight: FontWeight.bold,
                                    color: currentTheme.isDark ? Colors.white : Colors.black87,
                                  ),
                                ),
                                subtitle: Text(_zikrs[idx]['arabic']!),
                                trailing: _selectedZikrIndex == idx
                                    ? Icon(Icons.check_circle_rounded, color: currentTheme.accent)
                                    : null,
                                onTap: () {
                                  setState(() => _selectedZikrIndex = idx);
                                  _saveState();
                                  Navigator.pop(ctx);
                                },
                              ),
                            ),
                          ),
                        );
                      },
                    ),
                  ],
                ),
              ),

              const SizedBox(height: 20),

              // ---------------- টার্গেট অপশনস (৩৩ / ১০০ / অসীম) ----------------
              Row(
                mainAxisAlignment: MainAxisAlignment.center,
                children: [
                  _buildTargetChip(33, "৩৩ বার", currentTheme),
                  const SizedBox(width: 10),
                  _buildTargetChip(100, "১০০ বার", currentTheme),
                  const SizedBox(width: 10),
                  _buildTargetChip(0, "আনলিমিটেড", currentTheme),
                ],
              ),

              const SizedBox(height: 26),

              // ---------------- বিশাল ইন্টারঅ্যাক্টিভ তসবিহ বাটন ----------------
              ScaleTransition(
                scale: _pulseAnimation,
                child: GestureDetector(
                  onTap: _increment,
                  child: Container(
                    width: 220,
                    height: 220,
                    decoration: BoxDecoration(
                      shape: BoxShape.circle,
                      gradient: RadialGradient(
                        colors: [
                          currentTheme.cardBackground,
                          currentTheme.primary.withOpacity(0.12),
                          currentTheme.primary.withOpacity(0.25),
                        ],
                      ),
                      border: Border.all(color: currentTheme.accent, width: 4),
                      boxShadow: [
                        BoxShadow(
                          color: currentTheme.accent.withOpacity(0.4),
                          blurRadius: 24,
                          spreadRadius: 4,
                          offset: const Offset(0, 6),
                        ),
                      ],
                    ),
                    child: Stack(
                      alignment: Alignment.center,
                      children: [
                        // প্রোগ্রেস ইন্ডিকেটর বৃত্তাকার
                        SizedBox(
                          width: 210,
                          height: 210,
                          child: CircularProgressIndicator(
                            value: progress,
                            strokeWidth: 6,
                            backgroundColor: Colors.transparent,
                            valueColor: AlwaysStoppedAnimation<Color>(currentTheme.accent),
                          ),
                        ),
                        Column(
                          mainAxisAlignment: MainAxisAlignment.center,
                          children: [
                            Text(
                              _toBengaliNumeral(_counter.toString()),
                              style: TextStyle(
                                fontSize: 52,
                                fontWeight: FontWeight.w900,
                                color: currentTheme.isDark ? Colors.white : currentTheme.primary,
                                letterSpacing: 1,
                              ),
                            ),
                            if (_target > 0)
                              Text(
                                "টার্গেট: ${_toBengaliNumeral(_target.toString())}",
                                style: TextStyle(
                                  fontSize: 13,
                                  fontWeight: FontWeight.w600,
                                  color: currentTheme.accent,
                                ),
                              ),
                            const SizedBox(height: 6),
                            Row(
                              mainAxisSize: MainAxisSize.min,
                              children: [
                                Icon(Icons.touch_app_rounded, size: 14, color: currentTheme.accent),
                                const SizedBox(width: 4),
                                Text(
                                  "ট্যাপ করুন",
                                  style: TextStyle(
                                    fontSize: 11,
                                    color: currentTheme.isDark ? Colors.white60 : Colors.black54,
                                  ),
                                ),
                              ],
                            ),
                          ],
                        ),
                      ],
                    ),
                  ),
                ),
              ),

              const SizedBox(height: 30),

              // ---------------- সার্বিক পরিসংখ্যান কার্ড ----------------
              Container(
                padding: const EdgeInsets.symmetric(horizontal: 20, vertical: 14),
                decoration: BoxDecoration(
                  color: currentTheme.cardBackground,
                  borderRadius: BorderRadius.circular(16),
                  border: Border.all(color: currentTheme.primary.withOpacity(0.25)),
                  boxShadow: [
                    BoxShadow(
                      color: currentTheme.isDark ? Colors.black38 : Colors.black12,
                      blurRadius: 8,
                      offset: const Offset(0, 2),
                    ),
                  ],
                ),
                child: Row(
                  mainAxisAlignment: MainAxisAlignment.spaceBetween,
                  children: [
                    Row(
                      children: [
                        Icon(Icons.stars_rounded, color: currentTheme.accent, size: 24),
                        const SizedBox(width: 10),
                        Text(
                          "সর্বমোট পঠিত জিকর:",
                          style: TextStyle(
                            fontSize: 14,
                            fontWeight: FontWeight.w700,
                            color: currentTheme.isDark ? Colors.white70 : Colors.black87,
                          ),
                        ),
                      ],
                    ),
                    Text(
                      _toBengaliNumeral(_totalCount.toString()),
                      style: TextStyle(
                        fontSize: 18,
                        fontWeight: FontWeight.w900,
                        color: currentTheme.primary,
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

  Widget _buildTargetChip(int value, String label, AppThemeData theme) {
    final bool isSelected = _target == value;
    return GestureDetector(
      onTap: () {
        setState(() {
          _target = value;
          if (_target > 0 && _counter >= _target) _counter = 0;
        });
        _saveState();
      },
      child: AnimatedContainer(
        duration: const Duration(milliseconds: 200),
        padding: const EdgeInsets.symmetric(horizontal: 16, vertical: 8),
        decoration: BoxDecoration(
          color: isSelected ? theme.primary : theme.cardBackground,
          borderRadius: BorderRadius.circular(14),
          border: Border.all(
            color: isSelected ? theme.accent : theme.primary.withOpacity(0.25),
            width: isSelected ? 1.8 : 1.0,
          ),
          boxShadow: [
            if (isSelected)
              BoxShadow(
                color: theme.primary.withOpacity(0.35),
                blurRadius: 8,
                offset: const Offset(0, 2),
              ),
          ],
        ),
        child: Text(
          label,
          style: TextStyle(
            fontSize: 12.5,
            fontWeight: isSelected ? FontWeight.bold : FontWeight.w600,
            color: isSelected ? Colors.white : (theme.isDark ? Colors.white70 : Colors.black87),
          ),
        ),
      ),
    );
  }
}
