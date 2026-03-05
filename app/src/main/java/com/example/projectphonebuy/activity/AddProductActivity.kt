package com.example.projectphonebuy.activity

import android.app.Activity
import android.app.ProgressDialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.example.projectphonebuy.adapter.SelectedImageAdapter
import com.example.projectphonebuy.api.RetrofitClient
import com.example.projectphonebuy.databinding.ActivityAddProductBinding
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.InputStream
import java.util.UUID

class AddProductActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddProductBinding

    private lateinit var firestore: FirebaseFirestore
    private lateinit var imageAdapter: SelectedImageAdapter

    private val selectedImageUris = mutableListOf<Uri>()
    private val IMGBB_API_KEY = "267dcd001d616605b3d2afaf17205842"

    private val imagePickerLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            selectedImageUris.clear()
            if (result.data?.clipData != null) {
                val count = result.data!!.clipData!!.itemCount
                for (i in 0 until count) {
                    val imageUri = result.data!!.clipData!!.getItemAt(i).uri
                    selectedImageUris.add(imageUri)
                }
            } else if (result.data?.data != null) {
                val imageUri = result.data!!.data!!
                selectedImageUris.add(imageUri)
            }
            binding.rvProductImages.adapter?.notifyDataSetChanged()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityAddProductBinding.inflate(layoutInflater)
        setContentView(binding.root)

         setupToolbar()

        firestore = FirebaseFirestore.getInstance()
        setupRecyclerView()
        setupClickListeners()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowHomeEnabled(true)
        binding.toolbar.setNavigationOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }
    }

    private fun setupRecyclerView() {
        imageAdapter = SelectedImageAdapter(selectedImageUris)
        binding.rvProductImages.adapter = imageAdapter
    }

    private fun setupClickListeners() {
        binding.btnSelectImages.setOnClickListener { openGallery() }
        binding.btnSaveProduct.setOnClickListener {
            CoroutineScope(Dispatchers.Main).launch {
                saveProduct()
            }
        }
    }

    private fun openGallery() {
        val intent = Intent(Intent.ACTION_PICK, android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true)
        imagePickerLauncher.launch(intent)
    }

    private suspend fun saveProduct() {
        val name = binding.etProductName.text.toString().trim()
        val category = binding.etProductCategory.text.toString().trim()
        val colors = binding.etProductColors.text.toString().split(",").map { it.trim() }.filter { it.isNotEmpty() }
        val price = binding.etProductPrice.text.toString().trim().toDoubleOrNull()
        val spec = binding.etProductSpec.text.toString().trim()

        if (name.isEmpty() || category.isEmpty() || colors.isEmpty() || price == null || spec.isEmpty() || selectedImageUris.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập đầy đủ thông tin và chọn ít nhất 1 ảnh", Toast.LENGTH_LONG).show()
            return
        }

        val progressDialog = ProgressDialog(this).apply {
            setMessage("Đang xử lý...")
            setCancelable(false)
            show()
        }

        val uploadedImageUrls = mutableListOf<String>()
        var uploadSuccess = true

        withContext(Dispatchers.IO) {
            for ((index, uri) in selectedImageUris.withIndex()) {
                withContext(Dispatchers.Main) {
                    progressDialog.setMessage("Đang tải lên ảnh ${index + 1}/${selectedImageUris.size}...")
                }

                try {
                    val inputStream: InputStream? = contentResolver.openInputStream(uri)
                    val imageBytes = inputStream?.readBytes()
                    inputStream?.close()

                    if (imageBytes != null) {
                        val requestBody = imageBytes.toRequestBody("image/jpeg".toMediaTypeOrNull())
                        val imagePart = MultipartBody.Part.createFormData("image", "product_image.jpg", requestBody)
                        val response = RetrofitClient.instance.uploadImage(IMGBB_API_KEY, imagePart).execute()

                        if (response.isSuccessful && response.body()?.data?.url != null) {
                            uploadedImageUrls.add(response.body()!!.data.url)
                        } else {
                            uploadSuccess = false
                            break
                        }
                    } else {
                        uploadSuccess = false
                        break
                    }
                } catch (e: Exception) {
                    uploadSuccess = false
                    break
                }
            }
        }

        if (uploadSuccess && uploadedImageUrls.isNotEmpty()) {
            progressDialog.setMessage("Đang lưu thông tin sản phẩm...")
            saveProductToFirestore(name, category, colors, price, spec, uploadedImageUrls, progressDialog)
        } else {
            progressDialog.dismiss()
            Toast.makeText(this, "Tải ảnh thất bại, vui lòng thử lại.", Toast.LENGTH_LONG).show()
        }
    }

    private suspend fun saveProductToFirestore(
        name: String,
        category: String,
        colors: List<String>,
        price: Double,
        spec: String,
        imageUrls: List<String>,
        progressDialog: ProgressDialog
    ) {
        // Tạo một ID mới cho sản phẩm
        val newProductId = firestore.collection("products").document().id
        val productData = hashMapOf(
            "id" to newProductId,
            "name" to name,
            "category" to category,
            "colors" to colors,
            "price" to price,
            "description" to spec, // Sửa 'spec' thành 'description' để khớp với model Product
            "images" to imageUrls
        )

        try {
            firestore.collection("products").document(newProductId).set(productData).await()
            progressDialog.dismiss()
            Toast.makeText(this, "Thêm sản phẩm thành công!", Toast.LENGTH_SHORT).show()
            finish() // Đóng màn hình Add và quay lại Dashboard
        } catch (e: Exception) {
            progressDialog.dismiss()
            Toast.makeText(this, "Lỗi khi lưu vào Firestore: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }
}
