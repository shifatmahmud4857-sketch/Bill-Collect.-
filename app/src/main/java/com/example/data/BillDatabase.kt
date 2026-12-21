package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        BillEntity::class,
        BillAuditLogEntity::class,
        ExpenseEntity::class,
        ExpenseAuditLogEntity::class,
        BillReminderEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class BillDatabase : RoomDatabase() {
    abstract fun billDao(): BillDao

    companion object {
        @Volatile
        private var INSTANCE: BillDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE bills ADD COLUMN previousBillAmount INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE bills ADD COLUMN previousPaymentStatus INTEGER NOT NULL DEFAULT 1")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS expenses (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        category TEXT NOT NULL,
                        description TEXT NOT NULL,
                        amount INTEGER NOT NULL,
                        expenseDate TEXT NOT NULL,
                        expenseYear INTEGER NOT NULL,
                        expenseMonth INTEGER NOT NULL,
                        expenseTimeMillis INTEGER NOT NULL,
                        note TEXT NOT NULL,
                        createdAtMillis INTEGER NOT NULL,
                        updatedAtMillis INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_expenses_expenseDate ON expenses(expenseDate)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_expenses_expenseYear_expenseMonth ON expenses(expenseYear, expenseMonth)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_expenses_category ON expenses(category)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS expense_audit_logs (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        expenseId INTEGER NOT NULL,
                        action TEXT NOT NULL,
                        oldCategory TEXT NOT NULL,
                        oldDescription TEXT NOT NULL,
                        oldAmount INTEGER NOT NULL,
                        oldDate TEXT NOT NULL,
                        oldNote TEXT NOT NULL,
                        newCategory TEXT,
                        newDescription TEXT,
                        newAmount INTEGER,
                        newDate TEXT,
                        newNote TEXT,
                        changedAtMillis INTEGER NOT NULL,
                        changeDate TEXT NOT NULL,
                        changeTime TEXT NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_expense_audit_logs_expenseId ON expense_audit_logs(expenseId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_expense_audit_logs_changedAtMillis ON expense_audit_logs(changedAtMillis)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS bill_reminders (
                        customerId TEXT NOT NULL PRIMARY KEY,
                        customerName TEXT NOT NULL,
                        address TEXT NOT NULL,
                        previousAmount INTEGER NOT NULL,
                        lastCollectionDate TEXT NOT NULL,
                        nextCollectionDate TEXT NOT NULL,
                        reminderDate TEXT NOT NULL,
                        notificationId INTEGER NOT NULL,
                        updatedAtMillis INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_bill_reminders_reminderDate ON bill_reminders(reminderDate)")
            }
        }

        fun getInstance(context: Context): BillDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    BillDatabase::class.java,
                    "bill_collect_db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
