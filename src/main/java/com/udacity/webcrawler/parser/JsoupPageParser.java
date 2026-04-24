package com.udacity.webcrawler.parser;

import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

public class JsoupPageParser implements PageParser {
  private final String url;
  private final Set<String> ignoredWords;
  private final int timeoutMillis;

  public JsoupPageParser(String url, Set<String> ignoredWords, int timeoutMillis) {
    this.url = url;
    this.ignoredWords = ignoredWords;
    this.timeoutMillis = timeoutMillis;
  }

  @Override
  public Result parse() {
    try {
      Document document = Jsoup.connect(url).timeout(timeoutMillis).get();

      Map<String, Integer> counts = new HashMap<>();
      String[] words = document.body().text().toLowerCase(Locale.ROOT).split("[^a-z]+");
      for (String word : words) {
        if (word.isEmpty() || ignoredWords.contains(word)) {
          continue;
        }
        counts.merge(word, 1, Integer::sum);
      }

      Elements links = document.select("a[href]");
      List<String> discoveredLinks = new ArrayList<>();
      for (Element link : links) {
        String absolute = link.attr("abs:href");
        if (absolute.startsWith("http://") || absolute.startsWith("https://")) {
          discoveredLinks.add(normalize(absolute));
        }
      }

      return new Result(counts, discoveredLinks);
    } catch (IOException e) {
      return new Result(Map.of(), List.of());
    }
  }

  private String normalize(String target) {
    try {
      URL parsed = new URL(target);
      int port = parsed.getPort();
      String authority = parsed.getHost();
      if (port != -1 && port != parsed.getDefaultPort()) {
        authority = authority + ":" + port;
      }
      String path = parsed.getPath().isEmpty() ? "/" : parsed.getPath();
      return parsed.getProtocol() + "://" + authority + path;
    } catch (MalformedURLException e) {
      return target;
    }
  }
}
