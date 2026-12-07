package com.example.data.skills

enum class HfModelCategory(val label: String) {
    LLM("LLMs (3-Variant)"),
    IMAGE("Image Gen"),
    VIDEO("Video Gen"),
    VOICE_AUDIO("Voice / Music / STT")
}

data class HfModelVariant(
    val formatLabel: String, // Original, GGUF, Abliterated GGUF, FP8/T2V/TTS
    val repoId: String,
    val cliCommand: String
)

data class HfModelPackEntry(
    val id: String,
    val name: String,
    val category: HfModelCategory,
    val licenseOrNote: String,
    val summary: String,
    val variants: List<HfModelVariant>
)

data class SecondBrainLayerItem(
    val layerNumber: Int,
    val layerTitle: String,
    val concept: String,
    val repoName: String,
    val repoPath: String,
    val starsLabel: String,
    val roleSummary: String,
    val accentHex: Long
)

data class QuantPlaybookItem(
    val id: String,
    val title: String,
    val repoName: String,
    val repoPath: String,
    val starsLabel: String,
    val summary: String,
    val safetyRule: String
)

object EcosystemExtensions {

    val secondBrainLayers: List<SecondBrainLayerItem> = listOf(
        // Layer 1: Get it in
        SecondBrainLayerItem(
            layerNumber = 1,
            layerTitle = "Layer 1: Get It In",
            concept = "Parsing",
            repoName = "docling",
            repoPath = "github.com/docling-project/docling",
            starsLabel = "71.5K",
            roleSummary = "Turns messy PDFs, slides, and market tables into clean structured Markdown.",
            accentHex = 0xFF00E5FF
        ),
        SecondBrainLayerItem(
            layerNumber = 1,
            layerTitle = "Layer 1: Get It In",
            concept = "Chunking",
            repoName = "chonkie",
            repoPath = "github.com/chonkie-inc/chonkie",
            starsLabel = "4.9K",
            roleSummary = "Lightweight semantic chunker so RAG slices preserve full trading thesis context.",
            accentHex = 0xFF00E5FF
        ),
        SecondBrainLayerItem(
            layerNumber = 1,
            layerTitle = "Layer 1: Get It In",
            concept = "Embeddings",
            repoName = "BGE / FlagEmbedding",
            repoPath = "github.com/FlagOpen/FlagEmbedding",
            starsLabel = "12.4K",
            roleSummary = "Open local vector embeddings mapping related macro events close together.",
            accentHex = 0xFF00E5FF
        ),
        // Layer 2: Find it
        SecondBrainLayerItem(
            layerNumber = 2,
            layerTitle = "Layer 2: Find It",
            concept = "Hybrid Search",
            repoName = "qmd",
            repoPath = "github.com/tobi/qmd",
            starsLabel = "31.9K",
            roleSummary = "On-device BM25 + semantic + rerank engine for local wiki & research notes.",
            accentHex = 0xFFFFB020
        ),
        SecondBrainLayerItem(
            layerNumber = 2,
            layerTitle = "Layer 2: Find It",
            concept = "Knowledge Graph",
            repoName = "graphiti",
            repoPath = "github.com/getzep/graphiti",
            starsLabel = "33.3K",
            roleSummary = "Real-time temporal knowledge graph linking assets, catalysts, and thesis shifts.",
            accentHex = 0xFFFFB020
        ),
        SecondBrainLayerItem(
            layerNumber = 2,
            layerTitle = "Layer 2: Find It",
            concept = "Reranking",
            repoName = "rerankers",
            repoPath = "github.com/AnswerDotAI/rerankers",
            starsLabel = "1.6K",
            roleSummary = "Unified reranking API distilling top-50 candidate notes into top-3 high signal docs.",
            accentHex = 0xFFFFB020
        ),
        // Layer 3: Remember + Trust
        SecondBrainLayerItem(
            layerNumber = 3,
            layerTitle = "Layer 3: Remember + Trust",
            concept = "Agent Memory",
            repoName = "mem0",
            repoPath = "github.com/mem0ai/mem0",
            starsLabel = "70.1K",
            roleSummary = "Persistent cross-session memory recalling past trader risk overrides & post-mortems.",
            accentHex = 0xFF00E676
        ),
        SecondBrainLayerItem(
            layerNumber = 3,
            layerTitle = "Layer 3: Remember + Trust",
            concept = "Evals",
            repoName = "ragas",
            repoPath = "github.com/explodinggradients/ragas",
            starsLabel = "16.5K",
            roleSummary = "Automated faithfulness & groundedness scoring so the brain stays honest.",
            accentHex = 0xFF00E676
        ),
        SecondBrainLayerItem(
            layerNumber = 3,
            layerTitle = "Layer 3: Remember + Trust",
            concept = "Run Local",
            repoName = "ollama",
            repoPath = "github.com/ollama/ollama",
            starsLabel = "189.3K",
            roleSummary = "Air-gapped local model runner keeping private notes & GGUF quants on-device.",
            accentHex = 0xFF00E676
        )
    )

    val hfModelPack: List<HfModelPackEntry> = listOf(
        HfModelPackEntry(
            id = "qwen3_8_27b",
            name = "Qwen3.8 27B",
            category = HfModelCategory.LLM,
            licenseOrNote = "3 Variants (Original / GGUF / Abliterated)",
            summary = "High-reasoning flagship local LLM for multi-step macro synthesis and wiki ingestion.",
            variants = listOf(
                HfModelVariant("Original", "Qwen/Qwen3.8-27B", "hf download Qwen/Qwen3.8-27B --local-dir ./qwen3.8-27b"),
                HfModelVariant("GGUF", "unsloth/Qwen3.8-27B-GGUF", "hf download unsloth/Qwen3.8-27B-GGUF --local-dir ./qwen3.8-27b-gguf"),
                HfModelVariant("Abliterated GGUF", "huihui-ai/Huihui-Qwen3.8-27B-abliterated-GGUF", "hf download huihui-ai/Huihui-Qwen3.8-27B-abliterated-GGUF --local-dir ./qwen3.8-27b-abl")
            )
        ),
        HfModelPackEntry(
            id = "qwen3_8_flash_next",
            name = "Qwen3.8 Flash-Next",
            category = HfModelCategory.LLM,
            licenseOrNote = "3 Variants + Strata Quants",
            summary = "Ultra-fast local coding & AGENTS.md distillation model for rapid bot strategy loops.",
            variants = listOf(
                HfModelVariant("Original", "Qwen/Qwen3.8-Flash-Next", "hf download Qwen/Qwen3.8-Flash-Next --local-dir ./qwen3.8-flash-next"),
                HfModelVariant("GGUF", "unsloth/Qwen3.8-Flash-Next-GGUF", "hf download unsloth/Qwen3.8-Flash-Next-GGUF --local-dir ./qwen3.8-flash-next-gguf"),
                HfModelVariant("Abliterated GGUF", "alesha-pro/Qwen3.8-Flash-Next-Strata-abliterated-GGUF", "hf download alesha-pro/Qwen3.8-Flash-Next-Strata-abliterated-GGUF --local-dir ./qwen3.8-flash-next-abl")
            )
        ),
        HfModelPackEntry(
            id = "glm_5_3_flash",
            name = "GLM-5.3-Flash",
            category = HfModelCategory.LLM,
            licenseOrNote = "3 Variants + Maya-M Quants",
            summary = "Compact tool-calling and structured JSON extraction workhorse.",
            variants = listOf(
                HfModelVariant("Original", "zai-org/GLM-5.3-Flash", "hf download zai-org/GLM-5.3-Flash --local-dir ./glm-5.3-flash"),
                HfModelVariant("GGUF", "unsloth/GLM-5.3-Flash-GGUF", "hf download unsloth/GLM-5.3-Flash-GGUF --local-dir ./glm-5.3-flash-gguf"),
                HfModelVariant("Abliterated GGUF", "alesha-pro/GLM-5.3-Flash-MayaM-abliterated-GGUF", "hf download alesha-pro/GLM-5.3-Flash-MayaM-abliterated-GGUF --local-dir ./glm-5.3-flash-abl")
            )
        ),
        HfModelPackEntry(
            id = "deepseek_v4_1_flash",
            name = "DeepSeek V4.1 Flash 1017",
            category = HfModelCategory.LLM,
            licenseOrNote = "3 Variants (Original / GGUF / Abliterated)",
            summary = "Quantitative math, GPD tail modeling, and high-throughput code generation.",
            variants = listOf(
                HfModelVariant("Original", "deepseek-ai/DeepSeek-V4.1-Flash-1017", "hf download deepseek-ai/DeepSeek-V4.1-Flash-1017 --local-dir ./deepseek-v4.1-flash"),
                HfModelVariant("GGUF", "unsloth/DeepSeek-V4.1-Flash-1017-GGUF", "hf download unsloth/DeepSeek-V4.1-Flash-1017-GGUF --local-dir ./deepseek-v4.1-flash-gguf"),
                HfModelVariant("Abliterated GGUF", "huihui-ai/Huihui-DeepSeek-V4.1-Flash-1017-abliterated-GGUF", "hf download huihui-ai/Huihui-DeepSeek-V4.1-Flash-1017-abliterated-GGUF --local-dir ./deepseek-v4.1-flash-abl")
            )
        ),
        HfModelPackEntry(
            id = "image_suite",
            name = "Local Image Suite (Qwen-Image 2.1 / MOSS / FLUX.3)",
            category = HfModelCategory.IMAGE,
            licenseOrNote = "Apache 2.0 + ComfyUI Gated",
            summary = "Generate chart reports, strategy cards, and visual docs completely offline.",
            variants = listOf(
                HfModelVariant("Qwen-Image 2.1", "Qwen/Qwen-Image-2.1", "hf download Qwen/Qwen-Image-2.1 --local-dir ./qwen-image-2.1"),
                HfModelVariant("MOSS-Image Base", "OpenMOSS-Team/MOSS-Image-Base", "hf download OpenMOSS-Team/MOSS-Image-Base --local-dir ./moss-image-base"),
                HfModelVariant("FLUX.3 Klein (Gated)", "black-forest-labs/FLUX.3-Klein-ComfyUI", "hf download black-forest-labs/FLUX.3-Klein-ComfyUI --local-dir ./flux3-klein")
            )
        ),
        HfModelPackEntry(
            id = "video_suite",
            name = "Video Gen Suite (Wan 2.2 / Hunyuan 1.5 / LTX-2.5)",
            category = HfModelCategory.VIDEO,
            licenseOrNote = "Apache 2.0 + Open Weights",
            summary = "Automated market briefing reels and chart-replay explainer videos.",
            variants = listOf(
                HfModelVariant("Wan 2.2 T2V A14B", "Wan-AI/Wan2.2-T2V-A14B", "hf download Wan-AI/Wan2.2-T2V-A14B --local-dir ./wan2.2-t2v"),
                HfModelVariant("Wan 2.2 I2V A14B", "Wan-AI/Wan2.2-I2V-A14B", "hf download Wan-AI/Wan2.2-I2V-A14B --local-dir ./wan2.2-i2v"),
                HfModelVariant("HunyuanVideo 1.5", "tencent/HunyuanVideo-1.5", "hf download tencent/HunyuanVideo-1.5 --local-dir ./hunyuanvideo-1.5"),
                HfModelVariant("LTX-2.5", "Lightricks/LTX-2.5", "hf download Lightricks/LTX-2.5 --local-dir ./ltx-2.5")
            )
        ),
        HfModelPackEntry(
            id = "audio_stt_suite",
            name = "Voice, Music & STT (Fish S2 Pro / Qwen3-TTS / Whisper v3)",
            category = HfModelCategory.VOICE_AUDIO,
            licenseOrNote = "TTS + Music + Fast ASR",
            summary = "Voice trade desk alerts, multilingual market commentary, and audio ingestion.",
            variants = listOf(
                HfModelVariant("Fish Audio S2 Pro", "fishaudio/s2-pro", "hf download fishaudio/s2-pro --local-dir ./fish-s2-pro"),
                HfModelVariant("Qwen3-TTS 1.7B", "Qwen/Qwen3-TTS-12Hz-1.7B-Base", "hf download Qwen/Qwen3-TTS-12Hz-1.7B-Base --local-dir ./qwen3-tts"),
                HfModelVariant("ACE-Step 1.5", "ACE-Step/ACE-Step1.5", "hf download ACE-Step/ACE-Step1.5 --local-dir ./ace-step-1.5"),
                HfModelVariant("YuE2", "m-a-p/YuE2", "hf download m-a-p/YuE2 --local-dir ./yue2"),
                HfModelVariant("Whisper v3 Turbo", "openai/whisper-large-v3-turbo", "hf download openai/whisper-large-v3-turbo --local-dir ./whisper-v3-turbo")
            )
        )
    )

    val quantPlaybooks: List<QuantPlaybookItem> = listOf(
        QuantPlaybookItem(
            id = "pb_trading_agents",
            title = "Multi-Agent Bull/Bear Debate",
            repoName = "TradingAgents",
            repoPath = "github.com/TauricResearch/TradingAgents",
            starsLabel = "124K",
            summary = "Analyst, Bull/Bear Researcher, Trader & Risk Committee debate before sizing.",
            safetyRule = "Requires consensus >= 70% before committing order"
        ),
        QuantPlaybookItem(
            id = "pb_nofx_killswitch",
            title = "3-Strike Safety Kill Switch",
            repoName = "NOFX",
            repoPath = "github.com/NoFxAiOS/nofx",
            starsLabel = "11K",
            summary = "Pauses auto-execution automatically after 3 consecutive losing trades.",
            safetyRule = "Hard pause triggered at 3 consecutive closed losses"
        ),
        QuantPlaybookItem(
            id = "pb_hypergrok_desk",
            title = "7-Agent Derivatives Desk",
            repoName = "HyperGrok",
            repoPath = "github.com/HyperGrok/hypergrok",
            starsLabel = "300",
            summary = "7 specialized agents with human-in-the-loop approval before live routing.",
            safetyRule = "Manual approval required when drawdown > 4%"
        ),
        QuantPlaybookItem(
            id = "pb_polymarket_evt",
            title = "EVT/GPD Binary Edge Scanner",
            repoName = "Polymarket Agents",
            repoPath = "github.com/Polymarket/agents",
            starsLabel = "3.8K",
            summary = "Compares GPD tail exceedance P(M > x) against market odds minus fees.",
            safetyRule = "Trade only when net edge >= +2.5% after fees"
        ),
        QuantPlaybookItem(
            id = "pb_kronos_kline",
            title = "K-Line Candle Foundation Forecast",
            repoName = "Kronos",
            repoPath = "github.com/shiyu-coder/Kronos",
            starsLabel = "AAAI 2026",
            summary = "Tokenizer-based candlestick sequence forecasting fed directly into EVT bounds.",
            safetyRule = "Validate forecast against 24h liquidity depth"
        )
    )
}
