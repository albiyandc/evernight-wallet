package com.ivy.data.repository

import com.ivy.base.TestDispatchersProvider
import com.ivy.data.DataObserver
import com.ivy.data.DataWriteEvent
import com.ivy.data.DeleteOperation
import com.ivy.data.model.sync.Identifiable
import com.ivy.data.model.sync.UniqueId
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.collections.shouldBeEmpty
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.async
import kotlinx.coroutines.test.runTest
import org.junit.Test
import java.util.UUID

class RepositoryMemoTest {
    @Test
    fun `invalidate waits for in-flight read before clearing memo`() = runTest {
        val memo = RepositoryMemo<TestItem, TestId>(
            dataObserver = DataObserver(),
            dispatchers = TestDispatchersProvider,
            getDataWriteSaveEvent = { DataWriteEvent.AllDataChange },
            getDataWriteDeleteEvent = { _: DeleteOperation<TestId> -> DataWriteEvent.AllDataChange },
        )
        val readStarted = CompletableDeferred<Unit>()
        val releaseRead = CompletableDeferred<Unit>()
        val oldItem = TestItem(TestId(UUID.randomUUID()))

        val readJob = async {
            memo.findAll(
                findAllOperation = {
                    readStarted.complete(Unit)
                    releaseRead.await()
                    listOf(oldItem)
                },
                sortMemo = { toList() },
            )
        }
        readStarted.await()

        val invalidateJob = async { memo.invalidate() }
        invalidateJob.isCompleted.shouldBeFalse()
        releaseRead.complete(Unit)
        readJob.await()
        invalidateJob.await()

        memo.findAllMemoized.shouldBeFalse()
        memo.findAll(
            findAllOperation = { emptyList() },
            sortMemo = { toList() },
        ).shouldBeEmpty()
        memo.findAllMemoized.shouldBeTrue()
    }

    private data class TestId(override val value: UUID) : UniqueId

    private data class TestItem(override val id: TestId) : Identifiable<TestId>
}
