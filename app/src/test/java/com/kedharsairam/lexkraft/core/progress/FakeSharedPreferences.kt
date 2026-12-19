package com.kedharsairam.lexkraft.core.progress

import android.content.SharedPreferences

/**
 * In-memory SharedPreferences for store tests. Edits stage until
 * commit()/apply() lands them, and the fake records which of the two
 * was used, the stores' contract is synchronous commit(), and these
 * tests are the regression guard for exactly that.
 */
class FakeSharedPreferences : SharedPreferences {

    private val values = mutableMapOf<String, Any?>()

    var lastWriteWasCommit: Boolean? = null
        private set

    private fun applyPending(pending: Map<String, Any?>, removals: Set<String>, clearFirst: Boolean, committed: Boolean) {
        if (clearFirst) values.clear()
        values.keys.removeAll(removals)
        values.putAll(pending)
        lastWriteWasCommit = committed
    }

    override fun getAll(): MutableMap<String, *> = values

    override fun getString(key: String, defValue: String?): String? =
        values[key] as? String ?: defValue

    @Suppress("UNCHECKED_CAST")
    override fun getStringSet(key: String, defValues: MutableSet<String>?): MutableSet<String>? =
        (values[key] as? Set<String>)?.toMutableSet() ?: defValues

    override fun getInt(key: String, defValue: Int): Int = values[key] as? Int ?: defValue

    override fun getLong(key: String, defValue: Long): Long = values[key] as? Long ?: defValue

    override fun getFloat(key: String, defValue: Float): Float = values[key] as? Float ?: defValue

    override fun getBoolean(key: String, defValue: Boolean): Boolean =
        values[key] as? Boolean ?: defValue

    override fun contains(key: String): Boolean = values.containsKey(key)

    override fun edit(): SharedPreferences.Editor = FakeEditor()

    override fun registerOnSharedPreferenceChangeListener(
        listener: SharedPreferences.OnSharedPreferenceChangeListener,
    ) {
        // No listeners in tests; nothing to notify.
    }

    override fun unregisterOnSharedPreferenceChangeListener(
        listener: SharedPreferences.OnSharedPreferenceChangeListener,
    ) {
        // No listeners in tests; nothing to remove.
    }

    private inner class FakeEditor : SharedPreferences.Editor {
        private val pending = mutableMapOf<String, Any?>()
        private val removals = mutableSetOf<String>()
        private var clearFirst = false

        override fun putString(key: String, value: String?): SharedPreferences.Editor =
            also { pending[key] = value; removals.remove(key) }

        override fun putStringSet(key: String, valuesSet: MutableSet<String>?): SharedPreferences.Editor =
            also { pending[key] = valuesSet?.toSet(); removals.remove(key) }

        override fun putInt(key: String, value: Int): SharedPreferences.Editor =
            also { pending[key] = value; removals.remove(key) }

        override fun putLong(key: String, value: Long): SharedPreferences.Editor =
            also { pending[key] = value; removals.remove(key) }

        override fun putFloat(key: String, value: Float): SharedPreferences.Editor =
            also { pending[key] = value; removals.remove(key) }

        override fun putBoolean(key: String, value: Boolean): SharedPreferences.Editor =
            also { pending[key] = value; removals.remove(key) }

        override fun remove(key: String): SharedPreferences.Editor =
            also { pending.remove(key); removals.add(key) }

        override fun clear(): SharedPreferences.Editor = also { clearFirst = true }

        override fun commit(): Boolean {
            applyPending(pending, removals, clearFirst, committed = true)
            return true
        }

        override fun apply() {
            applyPending(pending, removals, clearFirst, committed = false)
        }
    }
}
