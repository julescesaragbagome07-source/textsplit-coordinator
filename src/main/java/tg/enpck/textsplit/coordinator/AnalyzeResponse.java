package tg.enpck.textsplit.coordinator;

public record AnalyzeResponse(
        long analysisId,
        String fragment1,
        int fragment1Words,
        String fragment2,
        int fragment2Words,
        int totalWords
) {}
