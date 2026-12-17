package dk.rpix.launcher.activities

import android.os.Bundle
import androidx.annotation.StringRes
import dk.rpix.launcher.BuildConfig
import dk.rpix.launcher.R
import dk.rpix.launcher.databinding.ActivityAboutBinding
import dk.rpix.launcher.databinding.ItemAboutLibraryBinding
import org.fossify.commons.extensions.getProperPrimaryColor
import org.fossify.commons.extensions.launchViewIntent
import org.fossify.commons.extensions.updateTextColors
import org.fossify.commons.extensions.viewBinding
import org.fossify.commons.helpers.NavigationIcon

class AboutActivity : SimpleActivity() {
    private val binding by viewBinding(ActivityAboutBinding::inflate)

    private class Library(val name: String, @param:StringRes val license: Int, val url: String)

    private val libraries = listOf(
        Library("Fossify Commons", R.string.about_license_gpl_with_bundled, "$FOSSIFY_ORG/Commons"),
        Library("AndroidX, Room", R.string.about_license_apache, "https://developer.android.com/jetpack/androidx"),
        Library(
            "Material Components for Android",
            R.string.about_license_apache,
            "https://github.com/material-components/material-components-android"
        ),
        Library("Kotlin", R.string.about_license_apache, "https://kotlinlang.org"),
        Library("Glide", R.string.about_license_glide, "https://github.com/bumptech/glide"),
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)

        setupEdgeToEdge(padBottomSystem = listOf(binding.aboutNestedScrollview))
        setupMaterialScrollListener(binding.aboutNestedScrollview, binding.aboutAppbar)

        binding.aboutVersion.text = getString(
            org.fossify.commons.R.string.version_placeholder,
            BuildConfig.VERSION_NAME
        )

        binding.aboutSourceCodeHolder.setOnClickListener { launchViewIntent(REPOSITORY) }
        binding.aboutReportProblemHolder.setOnClickListener { launchViewIntent("$REPOSITORY/issues") }
        binding.aboutChangelogHolder.setOnClickListener {
            launchViewIntent("$REPOSITORY/blob/main/CHANGELOG.md")
        }
        binding.aboutGplHolder.setOnClickListener { launchViewIntent("$REPOSITORY/blob/main/LICENSE") }
        binding.aboutBasedOnHolder.setOnClickListener { launchViewIntent("$FOSSIFY_ORG/Launcher") }

        setupLibraries()
    }

    override fun onResume() {
        super.onResume()
        setupTopAppBar(binding.aboutAppbar, NavigationIcon.Arrow)
        updateTextColors(binding.aboutHolder)

        arrayOf(
            binding.aboutProjectLabel,
            binding.aboutLicenseLabel,
            binding.aboutThirdPartyLabel
        ).forEach {
            it.setTextColor(getProperPrimaryColor())
        }
    }

    private fun setupLibraries() {
        libraries.forEach { library ->
            ItemAboutLibraryBinding.inflate(layoutInflater, binding.aboutThirdPartyHolder, true).apply {
                aboutLibraryName.text = library.name
                aboutLibraryLicense.setText(library.license)
                root.setOnClickListener { launchViewIntent(library.url) }
            }
        }
    }

    private companion object {
        const val REPOSITORY = "https://github.com/lianergoist/Launcher"
        const val FOSSIFY_ORG = "https://github.com/FossifyOrg"
    }
}
