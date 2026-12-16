package dev.azariadev.mei.mei.filter;

public record Token (
  String content,
  int start,
  int end
) {}