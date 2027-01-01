package com.qinghe.timetable.data

/**
 * 业务动作：所有对数据的修改都走这里，保证「改完就保存 + 通知界面刷新」。
 * 界面层只管调用这些函数，不再直接改 data。
 */
class TimetableActions(private val store: TimetableStore) {

    val data get() = store.data
    val settings get() = store.data.settings

    // ---------------- 课表 ----------------
    fun key(day: Int, periodId: String) = "$day-$periodId"

    fun lesson(day: Int, periodId: String): Lesson? = data.lessons[key(day, periodId)]

    fun saveLesson(day: Int, periodId: String, l: Lesson, bindTeacher: Boolean, oldKey: String? = null) {
        val k = key(day, periodId)
        if (oldKey != null && oldKey != k) data.lessons.remove(oldKey)
        data.lessons[k] = l
        if (bindTeacher && l.teacher.isNotEmpty()) data.teacherMap[l.subject] = l.teacher
        store.save()
    }

    fun moveLesson(key: String, newDay: Int, newPeriod: String) {
        val l = data.lessons[key] ?: return
        val target = key(newDay, newPeriod)
        if (target == key) return
        data.lessons.remove(key)
        data.lessons[target] = l
        store.save()
    }

    fun clearLesson(key: String) {
        data.lessons.remove(key)
        store.save()
    }

    /** 换课（两格互换），并记入换课记录 */
    fun swapLessons(from: String, to: String) {
        if (from == to) return
        val a = data.lessons[from] ?: return
        val b = data.lessons[to]
        data.lessons[to] = a
        if (b != null) data.lessons[from] = b else data.lessons.remove(from)
        data.swapLog.add(0, SwapEntry(from, to, System.currentTimeMillis()))
        while (data.swapLog.size > 30) data.swapLog.removeAt(data.swapLog.size - 1)
        store.save()
    }

    /**
     * 撤销一次换课。注意：换课后再换别的可能导致状态不再对应，
     * 这里只做「最近一条」的撤销并从记录里移除。
     */
    fun undoSwap(index: Int): Boolean {
        val e = data.swapLog.getOrNull(index) ?: return false
        val a = data.lessons[e.to]
        val b = data.lessons[e.from]
        if (a != null) data.lessons[e.from] = a else data.lessons.remove(e.from)
        if (b != null) data.lessons[e.to] = b else data.lessons.remove(e.to)
        data.swapLog.removeAt(index)
        store.save()
        return true
    }

    fun setProgress(key: String, text: String) {
        val l = data.lessons[key] ?: return
        data.lessons[key] = l.copy(progress = text)
        store.save()
    }

    // ---------------- 节次 ----------------
    fun updatePeriod(index: Int, label: String, start: String, end: String) {
        val p = settings.periods.getOrNull(index) ?: return
        val full = if (label.matches(Regex("\\d+"))) "第 $label 节" else label
        settings.periods[index] = p.copy(label = label, full = full, start = start, end = end)
        store.save()
    }

    fun addPeriod() {
        val n = settings.periods.size
        settings.periods.add(
            Period("p" + System.currentTimeMillis(), "$n", "第 $n 节", "19:00", "19:45")
        )
        store.save()
    }

    fun removePeriod(index: Int): Boolean {
        if (settings.periods.size <= 1) return false
        val pid = settings.periods[index].id
        val keys = data.lessons.keys.filter { it.substringAfter('-') == pid }
        keys.forEach { data.lessons.remove(it) }
        settings.periods.removeAt(index)
        store.save()
        return true
    }

    // ---------------- 设置 ----------------
    /** 浅色/深色共用同一个种子色，保证在任意模式下选色都立刻生效；深色主题页可再单独覆盖 darkSeed */
    fun setSeed(hex: String) { settings.seed = hex; settings.darkSeed = hex; store.save() }
    fun setDarkSeed(hex: String) { settings.darkSeed = hex; store.save() }
    fun setDark(on: Boolean) { settings.dark = on; store.save() }
    fun setLiquidGlass(on: Boolean) { settings.liquidGlass = on; store.save() }
    fun setGlassMode(mode: String) { settings.glassMode = mode; store.save() }
    fun setGlassUi(on: Boolean) { settings.glassUi = on; store.save() }
    fun nextDailyQuote() { settings.dailyQuoteOffset += 1; store.save() }
    fun setRegularFont(on: Boolean) { settings.regularFont = on; store.save() }
    fun setSubjectColor(subject: String, hex: String) { settings.subColors[subject] = hex; store.save() }
    fun resetSubjectColors() { settings.subColors.clear(); store.save() }
    fun setViewMode(mode: String) { settings.viewMode = mode; store.save() }
    fun setStyle(style: String) { settings.posterStyle = style; store.save() }
    fun setPosterTitle(t: String) { settings.posterTitle = t.ifBlank { "课 程 表" }; store.save() }
    fun setPosterTheme(t: String) { settings.posterTheme = t; store.save() }
    fun setPosterDecor(v: Boolean) { settings.posterDecor = v; store.save() }
    fun setCustomStyle(cs: CustomStyle) { settings.customStyle = cs; store.save() }
    fun setAutoUpdate(v: Boolean) { settings.autoUpdate = v; store.save() }
    fun setMirror(source: String, prefix: String) {
        settings.mirrorSource = source.ifEmpty { "gh-proxy" }
        settings.mirrorPrefix = prefix.trim()
        store.save()
    }
    fun setCity(c: String) { settings.city = c; store.save() }
    fun setRemind(on: Boolean, min: Int) { settings.remindOn = on; settings.remindMin = min.coerceIn(1, 60); store.save() }
    fun setGuided(v: Boolean) { settings.guided = v; store.save() }
    fun setUpdateInfo(tag: String, at: Long) { settings.lastTag = tag; settings.lastCheck = at; store.save() }

    fun saveProfile(nickname: String, avatar: String, school: String, klass: String, weekNo: Int, baseMonday: String) {
        settings.nickname = nickname.ifEmpty { "同学" }
        settings.avatar = avatar.ifEmpty { settings.nickname.take(1) }
        settings.school = school
        settings.klass = klass
        settings.weekNo = weekNo.coerceIn(1, 40)
        if (baseMonday.length >= 8) settings.baseMonday = baseMonday
        store.save()
    }

    // ---------------- 班级 / 模板 ----------------
    fun switchProfile(index: Int) {
        val p = data.profiles.getOrNull(index) ?: return
        data.activeProfile = index
        data.lessons.clear()
        data.lessons.putAll(p.lessons)
        settings.klass = p.name
        store.save()
    }

    fun addProfile(name: String) {
        if (name.isBlank()) return
        data.profiles.add(Profile(name, mutableMapOf()))
        switchProfile(data.profiles.size - 1)
    }

    // ---------------- 作业 / 考试 / 成绩 ----------------
    fun addTodo(text: String, subject: String) {
        if (text.isBlank()) return
        data.todos.add(Todo(text.trim(), false, subject))
        store.save()
    }

    fun toggleTodo(index: Int) {
        val t = data.todos.getOrNull(index) ?: return
        data.todos[index] = t.copy(done = !t.done)
        store.save()
    }

    fun removeTodo(index: Int) {
        data.todos.removeAt(index)
        store.save()
    }

    fun addExam(name: String, date: String) {
        if (name.isBlank() || date.isBlank()) return
        data.exams.add(Exam(name.trim(), date))
        store.save()
    }

    fun removeExam(index: Int) {
        data.exams.removeAt(index)
        store.save()
    }

    fun addGrade(subject: String, name: String, score: Double, full: Double, date: String) {
        data.grades.add(Grade(subject, name.ifBlank { "测验" }, score, full.coerceAtLeast(1.0), date))
        store.save()
    }

    fun removeGrade(index: Int) {
        data.grades.removeAt(index)
        store.save()
    }

    // ---------------- 打卡 / 专注 ----------------
    fun checkinToday() {
        val today = Dates.ymd(CalendarHolder.now())
        if (!data.checkins.contains(today)) {
            data.checkins.add(today)
            store.save()
        }
    }

    fun addFocus(minutes: Int) {
        data.focusLog.add(FocusEntry(Dates.ymd(CalendarHolder.now()), minutes))
        store.save()
    }

    fun bindTeacher(subject: String, teacher: String) {
        data.teacherMap[subject] = teacher
        store.save()
    }

    fun shareCode(): String {
        val arr = org.json.JSONObject()
        val l = org.json.JSONObject()
        data.lessons.forEach { (k, x) ->
            l.put(k, org.json.JSONArray().put(x.subject).put(x.teacher).put(x.room).put(x.note))
        }
        arr.put("v", 1).put("s", settings.klass).put("l", l)
        val json = arr.toString()
        return android.util.Base64.encodeToString(json.toByteArray(Charsets.UTF_8), android.util.Base64.NO_WRAP)
    }

    fun importShareCode(code: String): Boolean {
        return try {
            val raw = String(android.util.Base64.decode(code.trim(), android.util.Base64.DEFAULT), Charsets.UTF_8)
            val obj = org.json.JSONObject(raw)
            val l = obj.optJSONObject("l") ?: return false
            val nl = mutableMapOf<String, Lesson>()
            l.keys().forEach { k ->
                val a = l.getJSONArray(k)
                nl[k] = Lesson(a.optString(0, "study"), a.optString(1, ""), a.optString(2, ""), a.optString(3, ""))
            }
            data.lessons.clear(); data.lessons.putAll(nl)
            store.save()
            true
        } catch (e: Exception) { false }
    }

    // ---------------- 备份 ----------------
    fun exportBackupJson(): String = data.toJson().toString(2)

    fun importBackupJson(text: String): Boolean {
        return try {
            store.replace(org.json.JSONObject(text))
        } catch (e: Exception) {
            false
        }
    }
}

object CalendarHolder {
    fun now(): java.util.Calendar = java.util.Calendar.getInstance()
}
