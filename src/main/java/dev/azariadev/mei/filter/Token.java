package dev.azariadev.mei.filter;

public record Token (
  String content,
  int start,
  int end
) {}