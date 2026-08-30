package com.invisibleguardian.wifi.export

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import androidx.core.content.FileProvider
import com.invisibleguardian.wifi.data.model.RssiSample
import java.io.File
import java.io.FileWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Handles exporting collected RSSI samples into CSV format.
 * CSV Header: timestamp,rssi,smoothed_rssi,variation,label
 */
class DataExporter(private val context: Context) {

    /**
     * Exports a list of RSSI samples into a CSV file in the external files directory.
     * Returns the file reference if successful, null otherwise.
     */
    fun exportToCsv(samples: List<RssiSample>): File? {
        if (samples.isEmpty()) return null
        
        try {
            val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
            val filename = "invisible_guardian_export_$timestamp.csv"
            
            // Save in exports directory
            val exportDir = File(context.getExternalFilesDir(null), "exports")
            if (!exportDir.exists()) {
                exportDir.mkdirs()
            }
            
            val csvFile = File(exportDir, filename)
            val writer = FileWriter(csvFile)
            
            // CSV Headers
            writer.append("timestamp,rssi,smoothed_rssi,variation,label\n")
            
            // Write data rows
            for (sample in samples) {
                writer.append("${sample.timestamp},")
                writer.append("${sample.rssi},")
                writer.append(String.format(Locale.US, "%.4f,", sample.smoothedRssi))
                writer.append(String.format(Locale.US, "%.4f,", sample.variation))
                writer.append("${sample.label}\n")
            }
            
            writer.flush()
            writer.close()
            
            Log.d("DataExporter", "CSV exported successfully: ${csvFile.absolutePath}")
            return csvFile
        } catch (e: Exception) {
            Log.e("DataExporter", "Failed to export CSV", e)
            return null
        }
    }

    /**
     * Utility to share the exported CSV file using Android's system share sheet.
     */
    fun getShareIntent(file: File): Intent {
        val authority = "${context.packageName}.fileprovider"
        val fileUri: Uri = FileProvider.getUriForFile(context, authority, file)
        
        return Intent(Intent.ACTION_SEND).apply {
            type = "text/csv"
            putExtra(Intent.EXTRA_SUBJECT, "Invisible Guardian - Wi-Fi RSSI Export")
            putExtra(Intent.EXTRA_STREAM, fileUri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }
}
