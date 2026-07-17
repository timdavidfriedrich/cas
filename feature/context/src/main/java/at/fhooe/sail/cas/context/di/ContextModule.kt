package at.fhooe.sail.cas.context.di

import at.fhooe.sail.cas.context.domain.use_cases.ContextConditionEvaluator
import at.fhooe.sail.cas.context.ui.ContextViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val contextModule = module {
    single { ContextConditionEvaluator() }
    viewModel {
        ContextViewModel(
            contextRepository = get(),
        )
    }
}
