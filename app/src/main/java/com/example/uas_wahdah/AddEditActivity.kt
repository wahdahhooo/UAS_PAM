package com.example.uas_wahdah

import android.app.DatePickerDialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.example.uas_wahdah.databinding.ActivityAddEditBinding
import com.example.uas_wahdah.model.Incident
import com.example.uas_wahdah.network.RetrofitClient
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.File
import java.io.FileOutputStream
import java.util.*

class AddEditActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddEditBinding
    private var imageUri: Uri? = null
    private var incident: Incident? = null
    private var isEdit = false
    private var isNewImage = false


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddEditBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnSave.setOnClickListener {
            saveIncident()
        }

        val categories = arrayOf("Phishing", "Malware", "Penipuan Online", "Lainnya")
        binding.spCategory.adapter =
            ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, categories)

        val genders = arrayOf("Laki-laki", "Perempuan")
        binding.spGender.adapter =
            ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, genders)

        binding.btnDate.setOnClickListener {
            val c = Calendar.getInstance()
            DatePickerDialog(this, { _, y, m, d ->
                binding.btnDate.text = "$d/${m + 1}/$y"
            }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show()
        }

        binding.btnPickImage.setOnClickListener {
            val intent = Intent(Intent.ACTION_GET_CONTENT)
            intent.type = "image/*"
            startActivityForResult(intent, 100)
        }

        incident = intent.getParcelableExtra("incident")

        if (incident != null && incident!!.id > 0) {
            isEdit = true
            loadIncident(incident!!)
        } else {
            isEdit = false
        }

    }

        private fun loadIncident(data: Incident) {
        binding.etTitle.setText(data.title)
        binding.etDescription.setText(data.description)
        binding.spCategory.setSelection(
            (binding.spCategory.adapter as ArrayAdapter<String>).getPosition(data.category)
        )
        binding.spGender.setSelection(
            (binding.spGender.adapter as ArrayAdapter<String>).getPosition(data.gender)
        )
        binding.btnDate.text = data.date

            if (data.imagePath.isNotEmpty()) {
                Glide.with(this)
                    .load(data.imagePath)
                    .into(binding.ivPreview)

                imageUri = null
                isNewImage = false
            }

        }

    private fun saveIncident() {
        Toast.makeText(this, "MODE = " + if (isEdit) "UPDATE" else "ADD", Toast.LENGTH_SHORT).show()
        val title = binding.etTitle.text.toString()
        val desc = binding.etDescription.text.toString()
        val cat = binding.spCategory.selectedItem.toString()
        val gender = binding.spGender.selectedItem.toString()
        val date = binding.btnDate.text.toString()

        if (title.isEmpty() || desc.isEmpty() || date == "Pilih Tanggal") {
            Toast.makeText(this, "Lengkapi data", Toast.LENGTH_SHORT).show()
            return
        }

        val titleBody = title.toRequestBody("text/plain".toMediaType())
        val descBody = desc.toRequestBody("text/plain".toMediaType())
        val catBody = cat.toRequestBody("text/plain".toMediaType())
        val genderBody = gender.toRequestBody("text/plain".toMediaType())
        val dateBody = date.toRequestBody("text/plain".toMediaType())

        var imagePart: MultipartBody.Part? = null

        if (isNewImage && imageUri != null) {
            val file = uriToFile(imageUri!!)
            val requestFile = file.asRequestBody("image/*".toMediaType())

            val fileName = "image_${System.currentTimeMillis()}.jpg"
            imagePart = MultipartBody.Part.createFormData("image", fileName, requestFile)
        }

        if (isEdit) {

            if (incident == null || incident!!.id == 0) {
                Toast.makeText(this, "ID rusak, ulangi edit dari Home", Toast.LENGTH_SHORT).show()
                return
            }

            val idBody = incident!!.id.toString().toRequestBody("text/plain".toMediaType())

            RetrofitClient.instance.updateIncident(
                idBody,
                titleBody,
                descBody,
                catBody,
                genderBody,
                dateBody,
                imagePart
            ).enqueue(apiCallback("Data diperbarui"))

        } else {
            RetrofitClient.instance.addIncident(
                titleBody,
                descBody,
                catBody,
                genderBody,
                dateBody,
                imagePart
            ).enqueue(apiCallback("Data disimpan"))
        }
    }

    private fun apiCallback(msg: String) = object : Callback<ResponseBody> {
        override fun onResponse(call: Call<ResponseBody>, response: Response<ResponseBody>) {
            if (response.isSuccessful) {
                Toast.makeText(this@AddEditActivity, msg, Toast.LENGTH_SHORT).show()
                setResult(RESULT_OK)
                finish()
            } else {
                Toast.makeText(this@AddEditActivity, "Server error", Toast.LENGTH_SHORT).show()
            }
        }

        override fun onFailure(call: Call<ResponseBody>, t: Throwable) {
            Toast.makeText(this@AddEditActivity, "Network error", Toast.LENGTH_SHORT).show()
        }
    }

    private fun uriToFile(uri: Uri): File {
        val file = File(cacheDir, "upload.jpg")
        contentResolver.openInputStream(uri)?.use { input ->
            FileOutputStream(file).use { output ->
                input.copyTo(output)
            }
        }
        return file
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 100 && resultCode == RESULT_OK) {
            imageUri = data?.data
            isNewImage = true
            Glide.with(this).load(imageUri).into(binding.ivPreview)
        }
    }

}
