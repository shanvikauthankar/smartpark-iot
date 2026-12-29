package com.example.smartpark

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class SlotStatus {
    AVAILABLE, RESERVED, OCCUPIED
}

data class ParkingSlot(
    val id: Int,
    val status: SlotStatus,
    val entryTime: Long? = null,
    val expiryTime: Long? = null,
    val expiryAlertShown: Boolean = false
)

data class HistoryEvent(
    val slotId: Int,
    val event: String,
    val time: Long
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SmartParkApp()
        }
    }
}

@Composable
fun SmartParkApp() {

    val green = Color(0xFF219653)
    val red = Color(0xFFE05252)
    val blue = Color(0xFF3478C8)
    val bg = Color(0xFFF2F7F4)

    val slots = remember {
        mutableStateListOf(
            ParkingSlot(1, SlotStatus.AVAILABLE),
            ParkingSlot(2, SlotStatus.OCCUPIED),
            ParkingSlot(3, SlotStatus.AVAILABLE),
            ParkingSlot(4, SlotStatus.OCCUPIED)
        )
    }

    val history = remember {
        mutableStateListOf<HistoryEvent>()
    }

    var currentTime by remember {
        mutableLongStateOf(System.currentTimeMillis())
    }

    var selectedDuration by remember {
        mutableIntStateOf(30)
    }

    var showDurationMenu by remember {
        mutableStateOf(false)
    }

    var expiryDialogSlot by remember {
        mutableStateOf<Int?>(null)
    }

    val available = slots.count {
        it.status == SlotStatus.AVAILABLE
    }

    val reserved = slots.count {
        it.status == SlotStatus.RESERVED
    }

    val occupied = slots.count {
        it.status == SlotStatus.OCCUPIED
    }

    // Update countdown timers every second
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000)
            currentTime = System.currentTimeMillis()

            slots.forEachIndexed { index, slot ->
                if (
                    slot.status == SlotStatus.OCCUPIED &&
                    slot.expiryTime != null &&
                    currentTime >= slot.expiryTime &&
                    !slot.expiryAlertShown
                ) {
                    slots[index] = slot.copy(
                        expiryAlertShown = true
                    )

                    history.add(
                        HistoryEvent(
                            slot.id,
                            "TIME EXPIRED",
                            currentTime
                        )
                    )

                    expiryDialogSlot = slot.id
                }
            }
        }
    }

    fun addHistory(slotId: Int, event: String) {
        history.add(
            HistoryEvent(
                slotId,
                event,
                System.currentTimeMillis()
            )
        )
    }

    fun formatTime(time: Long): String {
        return SimpleDateFormat(
            "dd MMM yyyy, hh:mm:ss a",
            Locale.getDefault()
        ).format(Date(time))
    }

    fun remainingTime(slot: ParkingSlot): String {
        val expiry = slot.expiryTime ?: return ""

        val remaining = (expiry - currentTime)
            .coerceAtLeast(0L)

        val hours = remaining / 3600000
        val minutes = (remaining % 3600000) / 60000
        val seconds = (remaining % 60000) / 1000

        return String.format(
            Locale.getDefault(),
            "%02d:%02d:%02d",
            hours,
            minutes,
            seconds
        )
    }

    MaterialTheme {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(bg)
                .verticalScroll(rememberScrollState())
                .padding(18.dp)
        ) {

            Text(
                "SmartPark",
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                color = green
            )

            Text(
                "Smart Parking Management System",
                color = Color.DarkGray
            )

            Spacer(Modifier.height(22.dp))

            Text(
                "Parking Overview",
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(12.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                SummaryCard(
                    "Total", 4, Color.DarkGray,
                    Modifier.weight(1f)
                )

                SummaryCard(
                    "Available", available, green,
                    Modifier.weight(1f)
                )

                SummaryCard(
                    "Reserved", reserved, blue,
                    Modifier.weight(1f)
                )

                SummaryCard(
                    "Occupied", occupied, red,
                    Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(24.dp))

            Text(
                "Parking Duration",
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold
            )

            Box {
                OutlinedButton(
                    onClick = {
                        showDurationMenu = true
                    }
                ) {
                    Text("$selectedDuration minutes")
                }

                DropdownMenu(
                    expanded = showDurationMenu,
                    onDismissRequest = {
                        showDurationMenu = false
                    }
                ) {
                    listOf(30, 60, 120, 180).forEach {
                        DropdownMenuItem(
                            text = {
                                Text(
                                    if (it < 60) "$it minutes"
                                    else "${it / 60} hour(s)"
                                )
                            },
                            onClick = {
                                selectedDuration = it
                                showDurationMenu = false
                            }
                        )
                    }
                }
            }

            Text(
                "Choose a duration before checking in.",
                fontSize = 12.sp,
                color = Color.Gray
            )

            Spacer(Modifier.height(22.dp))

            Text(
                "Parking Slots",
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(10.dp))

            slots.forEachIndexed { index, slot ->

                val statusColor = when (slot.status) {
                    SlotStatus.AVAILABLE -> green
                    SlotStatus.RESERVED -> blue
                    SlotStatus.OCCUPIED -> red
                }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    shape = RoundedCornerShape(15.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White
                    )
                ) {

                    Column(
                        modifier = Modifier.padding(15.dp)
                    ) {

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement =
                                Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "Parking Slot ${slot.id}",
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.sp
                            )

                            Text(
                                slot.status.name,
                                color = statusColor,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        if (slot.status == SlotStatus.OCCUPIED) {
                            Spacer(Modifier.height(8.dp))

                            val expired =
                                slot.expiryTime != null &&
                                        currentTime >= slot.expiryTime

                            Text(
                                if (expired) {
                                    "Parking time expired!"
                                } else {
                                    "Time remaining: ${remainingTime(slot)}"
                                },
                                color = if (expired) red else green,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(Modifier.height(12.dp))

                        when (slot.status) {

                            SlotStatus.AVAILABLE -> {
                                Button(
                                    onClick = {
                                        slots[index] = slot.copy(
                                            status = SlotStatus.RESERVED
                                        )

                                        addHistory(
                                            slot.id,
                                            "RESERVATION"
                                        )
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = green
                                    )
                                ) {
                                    Text("Reserve")
                                }
                            }

                            SlotStatus.RESERVED -> {

                                Row(
                                    horizontalArrangement =
                                        Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = {
                                            val now =
                                                System.currentTimeMillis()

                                            slots[index] = slot.copy(
                                                status = SlotStatus.OCCUPIED,
                                                entryTime = now,
                                                expiryTime = now +
                                                        selectedDuration * 60000L,
                                                expiryAlertShown = false
                                            )

                                            addHistory(
                                                slot.id,
                                                "ENTRY"
                                            )
                                        },
                                        modifier = Modifier.weight(1f),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = green
                                        )
                                    ) {
                                        Text("Check In")
                                    }

                                    OutlinedButton(
                                        onClick = {
                                            slots[index] = slot.copy(
                                                status = SlotStatus.AVAILABLE
                                            )

                                            addHistory(
                                                slot.id,
                                                "CANCEL RESERVATION"
                                            )
                                        },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Cancel")
                                    }
                                }
                            }

                            SlotStatus.OCCUPIED -> {
                                Button(
                                    onClick = {
                                        slots[index] = ParkingSlot(
                                            id = slot.id,
                                            status = SlotStatus.AVAILABLE
                                        )

                                        addHistory(
                                            slot.id,
                                            "EXIT"
                                        )
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = red
                                    )
                                ) {
                                    Text("Check Out")
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(15.dp))

            if (available == 0) {
                Text(
                    "Parking Full! No spaces available.",
                    color = red,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp
                )
            }

            Spacer(Modifier.height(25.dp))

            Text(
                "Entry & Exit History",
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(10.dp))

            if (history.isEmpty()) {
                Text(
                    "No parking history yet.",
                    color = Color.Gray
                )
            } else {
                history.reversed().forEach { event ->

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color.White
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp)
                        ) {
                            Text(
                                "Slot ${event.slotId} - ${event.event}",
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                formatTime(event.time),
                                fontSize = 12.sp,
                                color = Color.Gray
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            Text(
                "Demo Mode • ESP32 connection pending",
                color = Color.Gray,
                fontSize = 12.sp
            )
        }
    }

    // Parking expiry alert
    expiryDialogSlot?.let { slotId ->

        AlertDialog(
            onDismissRequest = {
                expiryDialogSlot = null
            },
            title = {
                Text("Parking Time Expired!")
            },
            text = {
                Text(
                    "The parking time limit for Slot $slotId has ended. " +
                            "Please check out or arrange an extension."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        expiryDialogSlot = null
                    }
                ) {
                    Text("OK")
                }
            }
        )
    }
}

@Composable
fun SummaryCard(
    title: String,
    count: Int,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.height(100.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(5.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                count.toString(),
                fontSize = 23.sp,
                fontWeight = FontWeight.Bold,
                color = color
            )

            Text(
                title,
                fontSize = 10.sp,
                color = Color.DarkGray
            )
        }
    }
}
