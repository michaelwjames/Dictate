package net.devemperor.dictate.wear

import android.inputmethodservice.InputMethodService
import android.view.View
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner

class DictateInputMethodService : InputMethodService(), ViewModelStoreOwner {

    private val viewModelStore = ViewModelStore()

    override fun getViewModelStore(): ViewModelStore {
        return viewModelStore
    }

    override fun onCreateInputView(): View {
        val view = ComposeView(this)
        view.setContent {
            ImeScreen(inputConnectionProvider = { currentInputConnection })
        }

        val lifecycleOwner = object : androidx.lifecycle.LifecycleOwner {
            private val lifecycle = LifecycleRegistry(this)
            init {
                lifecycle.handleLifecycleEvent(Lifecycle.Event.ON_CREATE)
            }
            override fun getLifecycle(): Lifecycle {
                return lifecycle
            }
        }
        lifecycleOwner.lifecycle.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)
        view.setViewTreeLifecycleOwner(lifecycleOwner)
        view.setViewTreeViewModelStoreOwner(this)
        return view
    }
}
