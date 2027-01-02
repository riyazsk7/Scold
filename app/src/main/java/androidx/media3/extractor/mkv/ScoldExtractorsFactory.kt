package androidx.media3.extractor.mkv

import android.net.Uri
import androidx.media3.common.util.UnstableApi
import androidx.media3.extractor.DefaultExtractorsFactory
import androidx.media3.extractor.Extractor
import androidx.media3.extractor.ExtractorsFactory
import androidx.media3.extractor.text.DefaultSubtitleParserFactory

/**
 * Wraps [DefaultExtractorsFactory] and swaps stock [MatroskaExtractor] for
 * [UpdatedMatroskaExtractor] so MKV streams with recursive `SeekHead` entries
 * or rear-located `Cues` (common on Movies4u / HubCloud / FSL / Pixeldrain MKVs)
 * build a valid seek map instead of reporting unseekable or resetting to 0:00.
 */
@UnstableApi
class ScoldExtractorsFactory(
    private val delegate: DefaultExtractorsFactory
) : ExtractorsFactory {
    private val subtitleParserFactory = DefaultSubtitleParserFactory()

    override fun createExtractors(): Array<Extractor> =
        replaceMatroska(delegate.createExtractors())

    override fun createExtractors(
        uri: Uri,
        responseHeaders: Map<String, List<String>>
    ): Array<Extractor> = replaceMatroska(delegate.createExtractors(uri, responseHeaders))

    private fun replaceMatroska(extractors: Array<Extractor>): Array<Extractor> =
        Array(extractors.size) { index ->
            val extractor = extractors[index]
            if (extractor is MatroskaExtractor) {
                UpdatedMatroskaExtractor(subtitleParserFactory)
            } else {
                extractor
            }
        }
}
