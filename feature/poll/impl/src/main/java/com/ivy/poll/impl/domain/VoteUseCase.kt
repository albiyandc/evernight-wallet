package com.ivy.poll.impl.domain

import arrow.core.Either
import com.ivy.poll.data.model.PollId
import com.ivy.poll.data.model.PollOptionId
import javax.inject.Inject

class VoteUseCase @Inject constructor() {
  suspend fun vote(
    poll: PollId,
    option: PollOptionId,
  ): Either<String, Unit> {
    return Either.Left("Community polls are disabled in the Evernight Wallet standalone fork.")
  }
}
