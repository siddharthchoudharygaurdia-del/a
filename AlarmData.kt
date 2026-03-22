package com.schedule.alarm

data class AlarmEntry(val id: Int, val hour: Int, val minute: Int, val name: String)

object AlarmData {
    val alarms = listOf(
        // 6:00 AM - 7:00 AM
        AlarmEntry(0,  6,  0,  "Walk & Green Tea"),
        AlarmEntry(1,  6, 30,  "Fresh"),
        AlarmEntry(2,  6, 50,  "Walk"),
        // 7:00 AM - 8:00 AM
        AlarmEntry(3,  7,  0,  "Surya Namaskar & Exercise"),
        AlarmEntry(4,  7, 30,  "Shower"),
        AlarmEntry(5,  7, 50,  "Dress"),
        // 8:00 AM - 9:00 AM
        AlarmEntry(6,  8,  0,  "Slot 1"),
        AlarmEntry(7,  8, 30,  "Jot Down"),
        AlarmEntry(8,  8, 50,  "Rest & Music"),
        // 9:00 AM - 10:00 AM
        AlarmEntry(9,  9,  0,  "Slot 2"),
        AlarmEntry(10, 9, 30,  "Jot Down"),
        AlarmEntry(11, 9, 50,  "Home"),
        // 10:00 AM - 11:00 AM
        AlarmEntry(12, 10,  0, "Food"),
        AlarmEntry(13, 10, 30, "Walk"),
        AlarmEntry(14, 10, 50, "Get Ready"),
        // 11:00 AM - 12:00 PM
        AlarmEntry(15, 11,  0, "Slot 3"),
        AlarmEntry(16, 11, 30, "Jot Down"),
        AlarmEntry(17, 11, 50, "Rest & Music"),
        // 12:00 PM - 1:00 PM
        AlarmEntry(18, 12,  0, "Slot 4"),
        AlarmEntry(19, 12, 30, "Jot Down"),
        AlarmEntry(20, 12, 50, "Nap"),
        // 1:00 PM - 2:00 PM
        AlarmEntry(21, 13,  0, "Nap"),
        AlarmEntry(22, 13, 30, "Nap"),
        AlarmEntry(23, 13, 50, "Green Tea"),
        // 2:00 PM - 3:00 PM
        AlarmEntry(24, 14,  0, "Slot 5"),
        AlarmEntry(25, 14, 30, "Jot Down"),
        AlarmEntry(26, 14, 50, "Rest & Music"),
        // 3:00 PM - 4:00 PM
        AlarmEntry(27, 15,  0, "Slot 6"),
        AlarmEntry(28, 15, 30, "Jot Down"),
        AlarmEntry(29, 15, 50, "Rest & Music"),
        // 4:00 PM - 5:00 PM
        AlarmEntry(30, 16,  0, "Slot 7"),
        AlarmEntry(31, 16, 30, "Jot Down"),
        AlarmEntry(32, 16, 50, "Rest & Music"),
        // 5:00 PM - 6:00 PM
        AlarmEntry(33, 17,  0, "Slot 8"),
        AlarmEntry(34, 17, 30, "Jot Down"),
        AlarmEntry(35, 17, 50, "Home"),
        // 6:00 PM - 7:00 PM
        AlarmEntry(36, 18,  0, "Home"),
        AlarmEntry(37, 18, 30, "Home"),
        AlarmEntry(38, 18, 50, "Get Ready"),
        // 7:00 PM - 8:00 PM
        AlarmEntry(39, 19,  0, "Slot 9"),
        AlarmEntry(40, 19, 30, "Jot Down"),
        AlarmEntry(41, 19, 50, "Rest & Music"),
        // 8:00 PM - 9:00 PM
        AlarmEntry(42, 20,  0, "Slot 10"),
        AlarmEntry(43, 20, 30, "Jot Down"),
        AlarmEntry(44, 20, 50, "Rest & Music"),
        // 9:00 PM - 10:00 PM
        AlarmEntry(45, 21,  0, "Food"),
        AlarmEntry(46, 21, 30, "Talk"),
        AlarmEntry(47, 21, 50, "Walk"),
        // 10:00 PM - Sleep
        AlarmEntry(48, 22,  0, "Sleep")
    )
}
