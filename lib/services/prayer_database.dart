import 'dart:convert';
import 'package:flutter/material.dart';
import 'package:flutter/services.dart';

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
