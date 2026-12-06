package ru.nto.guestmanagement.mobile.task.a1
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ru.nto.guestmanagement.mobile.model.PassDetails
import ru.nto.guestmanagement.mobile.ui.TestIds
import java.time.format.DateTimeFormatter


@Composable
fun PassHolderCard(pass: PassDetails, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Text(
            text = pass.visitor.fullName,
            style = MaterialTheme.typography.titleLarge,
            maxLines = Int.MAX_VALUE,
            overflow = TextOverflow.Clip,
            modifier = Modifier.testTag(TestIds.PASS_HOLDER)
        )

        val organization = pass.visitor.organization
        if (!organization.isNullOrBlank()) {
            Text(
                text = organization,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier
                    .padding(top = 4.dp)
                    .testTag(TestIds.PASS_ORGANIZATION)
            )
        }

        Text(
            text = formatValidPeriod(pass),
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier
                .padding(top = 12.dp)
                .testTag(TestIds.PASS_VALID_PERIOD)
        )

        Text(
            text = formatEntriesLimit(pass.maxEntries),
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier
                .padding(top = 4.dp)
                .testTag(TestIds.PASS_ENTRIES_LIMIT)
        )
    }
}

private fun formatValidPeriod(pass: PassDetails): String {
    val from = pass.validFrom
    val to = pass.validTo

    val dateFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy")
    val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")
    val dateTimeFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")

    return if (from.toLocalDate() == to.toLocalDate()) {
        val date = from.format(dateFormatter)
        val time = "${from.format(timeFormatter)}–${to.format(timeFormatter)}"
        "Действует $date, $time"
    } else {
        val fromText = from.format(dateTimeFormatter)
        val toText = to.format(dateTimeFormatter)
        "Действует с $fromText по $toText"
    }
}

private fun formatEntriesLimit(maxEntries: Int): String {
    return if (maxEntries == 1) {
        "Разовый пропуск"
    } else {
        "Лимит: $maxEntries ${entriesWord(maxEntries)}"
    }
}

private fun entriesWord(count: Int): String {
    val lastDigit = count % 10
    val lastTwoDigits = count % 100

    return when {
        lastTwoDigits in 11..14 -> "проходов"
        lastDigit == 1 -> "проход"
        lastDigit in 2..4 -> "прохода"
        else -> "проходов"
    }
}