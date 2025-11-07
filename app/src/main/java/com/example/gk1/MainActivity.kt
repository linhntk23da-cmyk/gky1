package com.example.gk1

import android.content.Intent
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
import androidx.compose.material.icons.filled.MenuBook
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

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AddCourseScreen1()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddCourseScreen1() {
    val context = LocalContext.current
    val db = FirebaseFirestore.getInstance()

    var name by remember { mutableStateOf("") }
    var duration by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var imageUrl by remember { mutableStateOf("") }
    var uploading by remember { mutableStateOf(false) }


    val darkBlue = Color(0xFF1E3A8A)
    val mediumBlue = Color(0xFF3B82F6)
    val lightBlue = Color(0xFFBFDBFE)
    val white = Color(0xFFF8FAFC)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Thêm Sản phẩm Mới",
                        color = white,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    Icon(
                        imageVector = Icons.Filled.MenuBook,
                        contentDescription = null,
                        tint = white,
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
                Spacer(Modifier.height(16.dp))

                Text(
                    "Nhập thông tin sản phẩm",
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
                        unfocusedBorderColor = mediumBlue,
                        focusedLabelColor = darkBlue
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(12.dp))


                OutlinedTextField(
                    value = duration,
                    onValueChange = { duration = it },
                    label = { Text("Gía") },
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = darkBlue,
                        unfocusedBorderColor = mediumBlue,
                        focusedLabelColor = darkBlue
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(12.dp))


                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Danh múc sản phẩm") },
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = darkBlue,
                        unfocusedBorderColor = mediumBlue,
                        focusedLabelColor = darkBlue
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp)
                )

                Spacer(Modifier.height(12.dp))


                OutlinedTextField(
                    value = imageUrl,
                    onValueChange = { imageUrl = it },
                    label = { Text("Link hình ảnh (từ Internet)") },
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = darkBlue,
                        unfocusedBorderColor = mediumBlue,
                        focusedLabelColor = darkBlue
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(16.dp))


                if (imageUrl.isNotBlank()) {
                    Image(
                        painter = rememberAsyncImagePainter(imageUrl),
                        contentDescription = "preview",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                            .clip(RoundedCornerShape(16.dp))
                    )
                    Spacer(Modifier.height(16.dp))
                }

                Button(
                    onClick = {
                        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(duration) || TextUtils.isEmpty(description)) {
                            Toast.makeText(context, "Vui lòng điền đầy đủ thông tin!", Toast.LENGTH_SHORT).show()
                            return@Button
                        }

                        uploading = true

                        val course = Course(
                            courseID = null,
                            courseName = name,
                            courseDuration = duration,
                            courseDescription = description,
                            courseImageUrl = imageUrl,
                            courseImagePath = ""
                        )

                        db.collection("Courses").add(course)
                            .addOnSuccessListener {
                                uploading = false
                                Toast.makeText(context, "Đã thêm sản phẩm thành công!", Toast.LENGTH_SHORT).show()
                                name = ""
                                duration = ""
                                description = ""
                                imageUrl = ""
                            }
                            .addOnFailureListener { e ->
                                uploading = false
                                Toast.makeText(context, "Lỗi: ${e.message}", Toast.LENGTH_LONG).show()
                            }
                    },
                    enabled = !uploading,
                    colors = ButtonDefaults.buttonColors(containerColor = darkBlue),
                    shape = RoundedCornerShape(20.dp),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(55.dp)
                ) {
                    Text(
                        if (uploading) "Đang tải lên..." else "Thêm sản phẩm",
                        color = white,
                        fontSize = 18.sp
                    )
                }

                Spacer(Modifier.height(16.dp))


                OutlinedButton(
                    onClick = {
                        context.startActivity(Intent(context, CourseListActivity::class.java))
                    },
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = darkBlue
                    ),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(55.dp)
                ) {
                    Text("Xem danh sách sản phẩm", fontSize = 16.sp)
                }
            }
        }
    }
}
