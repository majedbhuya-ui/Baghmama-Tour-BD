package com.example.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.ImageUtils
import com.example.data.UserProfile
import com.example.localization.AppStrings
import com.example.ui.theme.CardBorderSubtle
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.CharcoalSurfaceHigh
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.CyanInfo
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.FireOrange
import com.example.ui.theme.FireOrangeLight
import com.example.ui.theme.RajdhaniFamily
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VictoryGold
import kotlinx.coroutines.launch

@Composable
fun UserAvatar(
    photoUrl: String,
    displayName: String,
    size: Dp = 40.dp,
    borderColor: Color = FireOrange,
    modifier: Modifier = Modifier
) {
    val dataBitmap = remember(photoUrl) {
        if (photoUrl.startsWith("data:image/")) ImageUtils.decodeDataImageToBitmap(photoUrl) else null
    }
    val initial = displayName.trim().take(1).uppercase().ifBlank { "P" }

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(CharcoalSurfaceHigh)
            .border(1.5.dp, borderColor.copy(alpha = 0.8f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        when {
            dataBitmap != null -> {
                Image(
                    bitmap = dataBitmap.asImageBitmap(),
                    contentDescription = displayName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            photoUrl.startsWith("https://") -> {
                AsyncImage(
                    model = photoUrl,
                    contentDescription = displayName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            else -> {
                Text(
                    text = initial,
                    fontFamily = RajdhaniFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = (size.value * 0.44f).sp,
                    color = FireOrangeLight
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileBottomSheet(
    userProfile: UserProfile?,
    googleEmail: String,
    googlePhotoUrl: String,
    googleDisplayName: String,
    totalMatchesJoined: Int,
    approvedMatchesCount: Int,
    isBusy: Boolean,
    strings: AppStrings,
    onToast: (String) -> Unit,
    onSaveProfile: (displayName: String, photoUrl: String, ffName: String, ffUid: String) -> Unit,
    onSignOut: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var displayName by remember {
        mutableStateOf(
            userProfile?.displayName?.takeIf { it.isNotBlank() }
                ?: googleDisplayName.takeIf { it.isNotBlank() }
                ?: "Player"
        )
    }
    var photoUrl by remember {
        mutableStateOf(
            userProfile?.photoUrl?.takeIf { it.isNotBlank() } ?: googlePhotoUrl
        )
    }
    var ffName by remember { mutableStateOf(userProfile?.ffName ?: "") }
    var ffUid by remember { mutableStateOf(userProfile?.ffUid ?: "") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val res = ImageUtils.encodeUriToDataImage(
                    context = context,
                    uri = uri,
                    maxDimensionPx = 240,
                    maxChars = 220_000
                )
                res.onSuccess { encoded ->
                    photoUrl = encoded
                    onToast(strings.imageLoaded)
                }.onFailure {
                    onToast(strings.imageTooLarge)
                }
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = CharcoalSurface,
        contentColor = TextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = strings.profileTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
                Surface(
                    color = EmeraldDark,
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, EmeraldLive.copy(alpha = 0.6f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.Verified, contentDescription = null, tint = EmeraldLive, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(strings.gmailVerifiedBadge, style = MaterialTheme.typography.labelSmall, color = EmeraldLive)
                    }
                }
            }

            // Avatar + Photo Picker Controls
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clickable {
                            photoPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                        .testTag("profile_avatar_picker")
                ) {
                    UserAvatar(
                        photoUrl = photoUrl,
                        displayName = displayName,
                        size = 92.dp,
                        borderColor = FireOrange
                    )
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(FireOrange)
                            .border(2.dp, CharcoalSurface, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CameraAlt,
                            contentDescription = strings.changePhotoBtn,
                            tint = TextPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                Text(
                    text = userProfile?.email?.ifBlank { googleEmail } ?: googleEmail,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            photoPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, FireOrange.copy(alpha = 0.7f)),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("profile_change_photo_btn")
                    ) {
                        Icon(Icons.Filled.CameraAlt, contentDescription = null, tint = FireOrangeLight, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.changePhotoBtn, color = FireOrangeLight, fontWeight = FontWeight.Bold)
                    }
                    if (googlePhotoUrl.isNotBlank() && photoUrl != googlePhotoUrl) {
                        OutlinedButton(
                            onClick = { photoUrl = googlePhotoUrl },
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, CardBorderSubtle),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Icon(Icons.Filled.Refresh, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(strings.resetPhotoBtn, color = TextSecondary)
                        }
                    }
                }
            }

            // Account Stats Strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(CharcoalSurfaceHigh)
                    .border(1.dp, CardBorderSubtle, RoundedCornerShape(14.dp))
                    .padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                ProfileStatItem(
                    label = strings.walletBalanceLabel,
                    value = "${strings.bdtSymbol}${userProfile?.walletBalance ?: 0L}",
                    color = VictoryGold
                )
                ProfileStatItem(
                    label = strings.totalMatchesJoinedLabel,
                    value = totalMatchesJoined.toString(),
                    color = CyanInfo
                )
                ProfileStatItem(
                    label = strings.approvedMatchesLabel,
                    value = approvedMatchesCount.toString(),
                    color = EmeraldLive
                )
            }

            // Editable Profile Fields
            EsportsTextField(
                value = displayName,
                onValueChange = { displayName = it; errorMsg = null },
                label = strings.profileNameLabel,
                placeholder = strings.profileNameHint,
                leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null, tint = FireOrangeLight) },
                tag = "profile_name_input"
            )
            EsportsTextField(
                value = ffName,
                onValueChange = { ffName = it; errorMsg = null },
                label = strings.ffNameLabel,
                placeholder = strings.ffNameHint,
                tag = "profile_ff_name_input"
            )
            EsportsTextField(
                value = ffUid,
                onValueChange = { ffUid = it.filter { ch -> ch.isDigit() }; errorMsg = null },
                label = strings.ffUidLabel,
                placeholder = strings.ffUidHint,
                keyboardType = KeyboardType.Number,
                tag = "profile_ff_uid_input"
            )

            if (errorMsg != null) {
                Text(errorMsg ?: "", style = MaterialTheme.typography.bodySmall, color = CrimsonError)
            }

            // Cloud-saved reassurance banner
            Surface(
                color = CharcoalSurfaceHigh,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, EmeraldLive.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Filled.CloudDone,
                        contentDescription = null,
                        tint = EmeraldLive,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = strings.profileCloudSavedNote,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }

            Button(
                onClick = {
                    val cleanName = displayName.trim()
                    val cleanUid = ffUid.trim()
                    when {
                        cleanName.isEmpty() -> errorMsg = strings.invalidProfileName
                        cleanUid.isNotEmpty() && !cleanUid.matches(Regex("^[0-9]{5,20}$")) -> errorMsg = strings.invalidFfUid
                        else -> onSaveProfile(cleanName, photoUrl.trim(), ffName.trim(), cleanUid)
                    }
                },
                enabled = !isBusy,
                colors = ButtonDefaults.buttonColors(containerColor = FireOrange),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("profile_save_button")
            ) {
                if (isBusy) {
                    CircularProgressIndicator(color = TextPrimary, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
                } else {
                    Text(strings.saveProfileBtn, color = TextPrimary, fontWeight = FontWeight.Bold)
                }
            }

            OutlinedButton(
                onClick = {
                    onDismiss()
                    onSignOut()
                },
                border = BorderStroke(1.dp, CrimsonError.copy(alpha = 0.7f)),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("profile_sign_out_button")
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = CrimsonError, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(strings.signOut, color = CrimsonError, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun ProfileStatItem(
    label: String,
    value: String,
    color: Color
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            fontFamily = RajdhaniFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 22.sp,
            color = color
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = TextMuted
        )
    }
}
