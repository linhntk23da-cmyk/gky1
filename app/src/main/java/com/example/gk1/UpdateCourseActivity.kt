package com.example.gk1

import android.os.Bundle
import android.text.TextUtils
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage

class UpdateCourseActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            UpdateCourseScreen()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpdateCourseScreen() {
    val context = LocalContext.current
    val activity = context as ComponentActivity
    val intent = activity.intent

    val courseID = intent.getStringExtra("courseID")
    var name by remember { mutableStateOf(intent.getStringExtra("courseName") ?: "") }
    var duration by remember { mutableStateOf(intent.getStringExtra("courseDuration") ?: "") }
    var description by remember { mutableStateOf(intent.getStringExtra("courseDescription") ?: "") }
    var imageUrl by remember { mutableStateOf(intent.getStringExtra("courseImageUrl") ?: "") }
    var imagePath by remember { mutableStateOf(intent.getStringExtra("courseImagePath") ?: "") }

    val db = FirebaseFirestore.getInstance()
    val storageRef = FirebaseStorage.getInstance().reference


    val darkBlue = Color(0xFF1E3A8A)
    val mediumBlue = Color(0xFF3B82F6)
    val lightBlue = Color(0xFFBFDBFE)
    val white = Color(0xFFF8FAFC)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Cập nhật sản phẩm",
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    Icon(
                        imageVector = Icons.Filled.Edit,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.padding(start = 12.dp)
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = darkBlue
                )
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.verticalGradient(listOf(mediumBlue, lightBlue))
                )
                .padding(padding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "Chỉnh sửa thông tin sản phẩm",
                    color = darkBlue,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(24.dp))

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Tên sản phẩm") },
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = darkBlue,
                        unfocusedBorderColor = lightBlue,
                        focusedLabelColor = darkBlue
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(12.dp))

                OutlinedTextField(
                    value = duration,
                    onValueChange = { duration = it },
                    label = { Text("Mô tả") },
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = darkBlue,
                        unfocusedBorderColor = lightBlue,
                        focusedLabelColor = darkBlue
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(12.dp))

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Danh mục sản phẩm") },
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = darkBlue,
                        unfocusedBorderColor = lightBlue,
                        focusedLabelColor = darkBlue
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp)
                )

                Spacer(Modifier.height(16.dp))


                if (imageUrl.isNotBlank()) {
                    Image(
                        painter = rememberAsyncImagePainter(imageUrl),
                        contentDescription = "img",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                            .clip(RoundedCornerShape(16.dp))
                    )
                    Spacer(Modifier.height(12.dp))
                }


                OutlinedTextField(
                    value = imageUrl,
                    onValueChange = { imageUrl = it },
                    label = { Text("Link hình ảnh (từ Internet)") },
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = darkBlue,
                        unfocusedBorderColor = lightBlue,
                        focusedLabelColor = darkBlue
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(20.dp))


                Button(
                    onClick = {
                        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(duration) || TextUtils.isEmpty(description)) {
                            Toast.makeText(context, "Vui lòng điền đầy đủ thông tin!", Toast.LENGTH_SHORT).show()
                            return@Button
                        }

                        val updated = Course(courseID, name, duration, description, imageUrl, imagePath)
                        db.collection("Courses").document(courseID!!).set(updated)
                            .addOnSuccessListener {
                                Toast.makeText(context, "Cập nhật thành công!", Toast.LENGTH_SHORT).show()
                                activity.finish()
                            }
                            .addOnFailureListener { e ->
                                Toast.makeText(context, "Lỗi: ${e.message}", Toast.LENGTH_LONG).show()
                            }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = darkBlue),
                    shape = RoundedCornerShape(20.dp),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(55.dp)
                ) {
                    Text("Cập nhật khóa học", color = Color.White, fontSize = 18.sp)
                }

                Spacer(Modifier.height(16.dp))


                OutlinedButton(
                    onClick = {
                        if (courseID != null) {
                            db.collection("Courses").document(courseID).delete()
                                .addOnSuccessListener {
                                    if (imagePath.isNotBlank()) storageRef.child(imagePath).delete()
                                    Toast.makeText(context, "Đã xóa sản phẩm", Toast.LENGTH_SHORT).show()
                                    activity.finish()
                                }
                                .addOnFailureListener { e ->
                                    Toast.makeText(context, "Lỗi xóa: ${e.message}", Toast.LENGTH_LONG).show()
                                }
                        }
                    },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = darkBlue),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(55.dp)
                ) {
                    Text("Xóa sản phẩm", fontSize = 18.sp)
                }
            }
        }
    }
}
