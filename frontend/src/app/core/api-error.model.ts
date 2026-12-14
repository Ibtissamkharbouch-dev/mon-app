export interface ProblemDetail {
  title?: string;
  status?: number;
  detail?: string;
  errors?: Record<string, string>;
}

export function extractErrorMessage(err: unknown, fallback: string): string {
  const body = (err as { error?: ProblemDetail })?.error;
  if (body?.errors) {
    return Object.values(body.errors).join(' ');
  }
  return body?.detail || fallback;
}