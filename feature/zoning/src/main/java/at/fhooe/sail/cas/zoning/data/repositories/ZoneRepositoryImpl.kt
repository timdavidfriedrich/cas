package at.fhooe.sail.cas.zoning.data.repositories

import android.content.Context
import android.util.Log
import at.fhooe.sail.cas.core.domain.entities.HexClaim
import at.fhooe.sail.cas.core.domain.entities.ZoneType
import at.fhooe.sail.cas.core.domain.repositories.ZoneRepository
import mil.nga.geopackage.GeoPackage
import mil.nga.geopackage.GeoPackageFactory
import mil.nga.geopackage.attributes.AttributesColumn
import mil.nga.geopackage.attributes.AttributesDao
import mil.nga.geopackage.attributes.AttributesTableMetadata
import mil.nga.geopackage.db.GeoPackageDataType

private const val TAG = "ZoneRepositoryImpl"

private const val DB_NAME = "Hagenberg-3857"

private const val TABLE = "zone_claims"
private const val COL_H3 = "h3"
private const val COL_ZONE = "zone_type"
private const val COL_VALUE = "value"

class ZoneRepositoryImpl(
    context: Context,
) : ZoneRepository {

    private val manager = GeoPackageFactory.getManager(context)
    private var geoPackage: GeoPackage? = null

    private fun open(): GeoPackage? {
        geoPackage?.let { return it }
        if (!manager.exists(DB_NAME)) {
            Log.w(TAG, "GeoPackage '$DB_NAME' not present yet")
            return null
        }
        return manager.open(DB_NAME).also { geoPackage = it }
    }

    private fun ensureTable(gp: GeoPackage) {
        if (gp.isTable(TABLE)) return
        val columns = listOf(
            AttributesColumn.createColumn(COL_H3, GeoPackageDataType.TEXT),
            AttributesColumn.createColumn(COL_ZONE, GeoPackageDataType.TEXT),
            AttributesColumn.createColumn(COL_VALUE, GeoPackageDataType.MEDIUMINT),
        )
        gp.createAttributesTable(AttributesTableMetadata.create(TABLE, columns))
        Log.i(TAG, "created attributes table '$TABLE'")
    }

    private fun dao(): AttributesDao? {
        val gp = open() ?: return null
        ensureTable(gp)
        return gp.getAttributesDao(TABLE)
    }

    override fun loadClaims(): List<HexClaim> {
        val dao = dao() ?: return emptyList()
        val result = mutableListOf<HexClaim>()
        val cursor = dao.queryForAll()
        try {
            while (cursor.moveToNext()) {
                val row = cursor.getRow()
                val cellId = row.getValue(COL_H3) as? String ?: continue
                val zone = (row.getValue(COL_ZONE) as? String)
                    ?.let { ZoneType.fromDslToken(it) } ?: continue
                val value = (row.getValue(COL_VALUE) as? Number)?.toInt() ?: 0
                result.add(HexClaim(cellId, zone, value))
            }
        } catch (e: Exception) {
            Log.e(TAG, "loadClaims() failed", e)
        } finally {
            cursor.close()
        }
        return result
    }

    override fun saveClaim(cellId: String, zoneType: ZoneType, value: Int) {
        val dao = dao() ?: return
        try {
            // Upsert by cell: clear any existing row for this h3, then insert.
            dao.delete("$COL_H3 = ?", arrayOf(cellId))
            val row = dao.newRow()
            row.setValue(COL_H3, cellId)
            row.setValue(COL_ZONE, zoneType.dslToken)
            row.setValue(COL_VALUE, value)
            dao.insert(row)
        } catch (e: Exception) {
            Log.e(TAG, "saveClaim() failed for $cellId", e)
        }
    }

    override fun deleteClaim(cellId: String) {
        val dao = dao() ?: return
        try {
            dao.delete("$COL_H3 = ?", arrayOf(cellId))
        } catch (e: Exception) {
            Log.e(TAG, "deleteClaim() failed for $cellId", e)
        }
    }
}
