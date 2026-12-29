package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.StudyCatalog
import com.example.data.TeacherProfile
import com.example.ui.components.BranchNeonPalette
import com.example.ui.components.NeonBranchChip
import com.example.ui.components.ReportBottomScrollState

private data class DersBranchGroup(
    val id: String,
    val title: String,
    val subjectIds: Set<String>
)

private val DERS_BRANCH_GROUPS = listOf(
    DersBranchGroup(
        id = "mat",
        title = "Matematik",
        subjectIds = setOf("mat", "geometri")
    ),
    DersBranchGroup(
        id = "turkce",
        title = "Türkçe",
        subjectIds = setOf("turkce")
    ),
    DersBranchGroup(
        id = "sosyal",
        title = "Sosyal",
        subjectIds = setOf("tarih", "cografya", "felsefe", "din")
    ),
    DersBranchGroup(
        id = "fen",
        title = "Fen",
        subjectIds = setOf("fizik", "kimya", "biyoloji")
    )
)

private fun resolveDersGroup(selectedSubjectId: String?): DersBranchGroup {
    if (selectedSubjectId.isNullOrBlank()) return DERS_BRANCH_GROUPS.first()
    return DERS_BRANCH_GROUPS.firstOrNull { it.id == selectedSubjectId }
        ?: DERS_BRANCH_GROUPS.firstOrNull { it.subjectIds.contains(selectedSubjectId) }
        ?: DERS_BRANCH_GROUPS.first()
}

@Composable
fun DerslerScreen(
    selectedSubjectId: String?,
    onSelectSubjectId: (String) -> Unit,
    onSelectTeacher: (TeacherProfile) -> Unit,
    onAtBottomChanged: (Boolean) -> Unit = {}
) {
    val activeGroup = resolveDersGroup(selectedSubjectId)

    Column(modifier = Modifier.fillMaxSize()) {
        // Fixed Header + 4 Clean Merged TYT Branch Pills with subtle neon inner glow
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 10.dp)
        ) {
            Text(
                text = activeGroup.title,
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(10.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(DERS_BRANCH_GROUPS, key = { it.id }) { group ->
                    NeonBranchChip(
                        label = group.title,
                        neonColor = BranchNeonPalette.forBranchKey(group.id),
                        selected = activeGroup.id == group.id,
                        onClick = { onSelectSubjectId(group.id) },
                        testTag = "filter_subject_${group.id}"
                    )
                }
            }
        }

        // Smooth animated transition when switching between branch groups
        AnimatedContent(
            targetState = activeGroup,
            transitionSpec = {
                (fadeIn(tween(240)) + slideInVertically(tween(260)) { it / 18 })
                    .togetherWith(fadeOut(tween(150)))
            },
            label = "subject_teacher_list_transition",
            modifier = Modifier.weight(1f)
        ) { group ->
            val filteredTeachers = remember(group.id) {
                StudyCatalog.teachers.filter { teacher ->
                    group.subjectIds.contains(teacher.subjectId) ||
                        teacher.secondarySubjectIds.any { group.subjectIds.contains(it) }
                }
            }
            val isMergedGroup = group.id == "sosyal" || group.id == "fen"
            val listState = rememberLazyListState()
            ReportBottomScrollState(listState = listState, onAtBottomChanged = onAtBottomChanged)

            LazyColumn(
                state = listState,
                contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 6.dp, bottom = 92.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                item {
                    Text(
                        text = "Hocalar ve Kamplar",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

                items(filteredTeachers, key = { it.id }) { teacher ->
                    TeacherBannerCard(
                        teacher = teacher,
                        showBranchName = isMergedGroup,
                        onOpenTeacherCamps = { onSelectTeacher(teacher) },
                        modifier = Modifier.animateItem()
                    )
                }
            }
        }
    }
}

@Composable
private fun TeacherBannerCard(
    teacher: TeacherProfile,
    showBranchName: Boolean,
    onOpenTeacherCamps: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cardShape = RoundedCornerShape(22.dp)
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.97f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "teacher_card_scale_${teacher.id}"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(10.dp, cardShape)
            .clip(cardShape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, cardShape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onOpenTeacherCamps
            )
            .testTag("teacher_card_${teacher.id}")
    ) {
        // Pure unobstructed 16:9 teacher studio photograph (ZERO text or badge overlays on top!)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
        ) {
            Image(
                painter = painterResource(id = teacher.imageRes),
                contentDescription = "${teacher.name} - ${teacher.subjectName}",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = if (showBranchName) "${teacher.name} · ${teacher.subjectName}" else teacher.name,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Button(
                onClick = onOpenTeacherCamps,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("teacher_watch_${teacher.id}")
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Kampları ve Videoları Aç",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
