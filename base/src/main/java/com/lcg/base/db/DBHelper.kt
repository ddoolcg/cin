package com.lcg.base.db

import android.content.Context
import android.database.SQLException
import android.database.sqlite.SQLiteDatabase
import com.j256.ormlite.android.DatabaseTableConfigUtil
import com.j256.ormlite.android.apptools.OrmLiteSqliteOpenHelper
import com.j256.ormlite.dao.Dao
import com.j256.ormlite.dao.DaoManager
import com.j256.ormlite.support.ConnectionSource
import com.j256.ormlite.table.DatabaseTableConfig
import com.j256.ormlite.table.TableUtils
import com.lcg.mylibrary.utils.UIUtils

/**
 * 数据库操作管理工具类
 *
 *
 * 我们需要自定义一个类继承自ORMlite给我们提供的OrmLiteSqliteOpenHelper，创建一个构造方法，重写两个方法onCreate()和onUpgrade()
 * 在onCreate()方法中使用TableUtils类中的createTable()方法初始化数据表
 * 在onUpgrade()方法中我们可以先删除所有表，然后调用onCreate()方法中的代码重新创建表
 *
 *
 * 我们需要对这个类进行单例，保证整个APP中只有一个SQLite Connection对象
 *
 *
 * 这个类通过一个Map集合来管理APP中所有的DAO，只有当第一次调用这个DAO类时才会创建这个对象（并存入Map集合中）
 * 其他时候都是直接根据实体类的路径从Map集合中取出DAO对象直接调用
 */
class DBHelper private constructor(context: Context) :
    OrmLiteSqliteOpenHelper(context, DATABASE_NAME, null, 1) {
    // 创建数据库时调用的方法
    override fun onCreate(database: SQLiteDatabase, connectionSource: ConnectionSource) {
        try {
            TableUtils.createTable(connectionSource, HttpCache::class.java)
            TableUtils.createTable(connectionSource, EditorCache::class.java)
        } catch (e: SQLException) {
            e.printStackTrace()
        }
    }

    // 数据库版本更新时调用的方法
    override fun onUpgrade(
        database: SQLiteDatabase,
        connectionSource: ConnectionSource,
        oldVersion: Int,
        newVersion: Int
    ) {
        try {
//            TableUtils.dropTable<HttpCache, Long>(connectionSource, HttpCache::class.java, true)
        } catch (e: SQLException) {
            e.printStackTrace()
        }
    }

    private fun <T> getTableConfig(clazz: Class<T>): DatabaseTableConfig<T> {
        val tableConfig = DatabaseTableConfigUtil.fromClass(connectionSource, clazz)
        tableConfig.tableName = clazz.simpleName
        //        tableConfig.fieldConfigs.forEach {
        //            it.isGeneratedId = false
        //        }
        return tableConfig
    }

    override fun <D : Dao<T, *>, T : Any?> getDao(clazz: Class<T>): D {
        return DaoManager.createDao(getConnectionSource(), getTableConfig(clazz))
    }

    companion object {
        // 数据库名称
        const val DATABASE_NAME = "DataCache.db"

        // 本类的单例实例
        val instance: DBHelper by lazy {
            DBHelper(UIUtils.getContext())
        }
    }
}

