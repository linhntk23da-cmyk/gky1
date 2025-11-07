package com.example.gk1

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.List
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter
import com.google.firebase.firestore.FirebaseFirestore

class CourseListActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CourseListScreen()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CourseListScreen() {
    val db = FirebaseFirestore.getInstance()
    val context = LocalContext.current
    var courses by remember { mutableStateOf(listOf<Course>()) }


    val darkBlue = Color(0xFF1E3A8A)
    val mediumBlue = Color(0xFF3B82F6)
    val lightBlue = Color(0xFFBFDBFE)
    val white = Color(0xFFF8FAFC)


    LaunchedEffect(Unit) {
        db.collection("Courses")
            .get()
            .addOnSuccessListener { snapshot ->
                courses = snapshot.documents.mapNotNull { doc ->
                    doc.toObject(Course::class.java)?.apply { courseID = doc.id }
                }
            }
            .addOnFailureListener {

            }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Danh sách sản phẩm",
                        color = white,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    Icon(
                        imageVector = Icons.Filled.List,
                        contentDescription = "Danh sách",
                        tint = white,
                        modifier = Modifier.padding(start = 12.dp)
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = darkBlue
                )
            )
        },
        containerColor = Color.Transparent
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(mediumBlue, lightBlue)
                    )
                )
                .padding(paddingValues)
        ) {
            when {
                courses.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "Không có sản phẩm nào",
                            color = darkBlue,
                            fontSize = 18.sp
                        )
                    }
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(12.dp)
                    ) {
                        items(courses) { course ->
                            CourseItem(course = course) {
                                val intent = Intent(context, UpdateCourseActivity::class.java).apply {
                                    putExtra("courseID", course.courseID)
                                    putExtra("courseName", course.courseName)
                                    putExtra("courseDuration", course.courseDuration)
                                    putExtra("courseDescription", course.courseDescription)
                                    putExtra("courseImageUrl", course.courseImageUrl)
                                    putExtra("courseImagePath", course.courseImagePath)
                                }
                                context.startActivity(intent)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CourseItem(course: Course, onClick: () -> Unit) {
    val darkBlue = Color(0xFF1E3A8A)
    val mediumBlue = Color(0xFF3B82F6)
    val white = Color(0xFFF8FAFC)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = white
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {

            Text(
                text = course.courseName ?: "Không rõ tên",
                color = darkBlue,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(Modifier.height(6.dp))


            Text(
                text = "Gía: ${course.courseDuration ?: "Không rõ"}",
                color = mediumBlue,
                fontSize = 15.sp
            )

            Spacer(Modifier.height(6.dp))

            // 🔹 Mô tả
            Text(
                text = course.courseDescription ?: "",
                color = Color.DarkGray,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(Modifier.height(10.dp))

            // 🔹 Ảnh khóa học
            if (!course.courseImageUrl.isNullOrBlank()) {
                Image(
                    painter = rememberAsyncImagePainter(course.courseImageUrl),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(RoundedCornerShape(12.dp))
                )
            }
        }
    }
}
