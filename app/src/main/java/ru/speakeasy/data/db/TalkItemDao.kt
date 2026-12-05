package ru.speakeasy.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TalkItemDao {
    // корневые элементы
    @Query("""
        select talk_items.*, (select count(*) from talk_items as children
                                where children.parentId = talk_items.id) as childrenCount
        from talk_items
        where talk_items.parentId is null
        and talk_items.isActive = 1
        order by talk_items.sortOrder asc, talk_items.id asc
    """)
    fun observeRootItems(): Flow<List<TalkItemEntityWithType>>

    // дочерние элементы для выбранного элемента
    @Query("""
        select talk_items.*, (select count(*) from talk_items as children
                                where children.parentId = talk_items.id) as childrenCount
        from talk_items
        where talk_items.parentId = :itemId
        and talk_items.isActive = 1
        order by talk_items.sortOrder asc, talk_items.id asc
    """)
    fun observeChildItemsByItem(itemId: Long): Flow<List<TalkItemEntityWithType>>

    @Query("""
        select talk_items.*, 
               (select count(*) from talk_items children where children.parentId = talk_items.id) AS childrenCount 
        from talk_items 
        where (:parentId IS NULL AND talk_items.parentId IS NULL) OR talk_items.parentId = :parentId
        order by talk_items.sortOrder asc, talk_items.id asc
    """)
    fun observeAllItemsForEditor(parentId: Long?): Flow<List<TalkItemEntityWithType>>

    // реактивное получение одного элемента
    @Query("""
        select talk_items.* from talk_items where id = :itemId limit 1
    """ )
    fun observeItemById(itemId: Long): Flow<TalkItemEntity?>

    // разовый запрос одного элемента
    @Query("""
        select talk_items.* from talk_items where id = :itemId limit 1
    """ )
    suspend fun getItemById(itemId: Long): TalkItemEntity?

    @Query("select talk_items.* from talk_items where parentId is null")
    suspend fun getRootItemsOnce(): List<TalkItemEntity>

    @Query("select exists (select 'x' from talk_items where code = :code and id != :excludeId)")
    suspend fun isCodeExists(code: String, excludeId: Long = 0): Boolean

    @Query("update talk_items set code = :code where id = :id")
    suspend fun updateItemCode(id: Long, code: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItem(item: TalkItemEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<TalkItemEntity>)

    @Update
    suspend fun updateItem(item: TalkItemEntity)

    @Query("update talk_items set isActive = :isActive where id = :itemId")
    suspend fun setItemActive(itemId: Long, isActive: Boolean)

    @Delete
    suspend fun deleteItem(item: TalkItemEntity)


}