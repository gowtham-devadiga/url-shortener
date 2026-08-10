import { useState } from "react";
import "./App.css";

const API_BASE_URL =
  import.meta.env.VITE_API_BASE_URL || "http://localhost:8080";

function App() {
  // URL Shortener
  const [originalUrl, setOriginalUrl] = useState("");
  const [customAlias, setCustomAlias] = useState("");
  const [expiresAt, setExpiresAt] = useState("");
  const [shortUrl, setShortUrl] = useState("");
  const [createdShortCode, setCreatedShortCode] = useState("");
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);
  const [copyMessage, setCopyMessage] = useState("");

  // Analytics
  const [analyticsCode, setAnalyticsCode] = useState("");
  const [analytics, setAnalytics] = useState(null);
  const [analyticsError, setAnalyticsError] = useState("");
  const [analyticsLoading, setAnalyticsLoading] = useState(false);

  const handleSubmit = async (event) => {
    event.preventDefault();

    setError("");
    setShortUrl("");
    setCreatedShortCode("");
    setCopyMessage("");

    if (!originalUrl.trim()) {
      setError("Please enter a URL.");
      return;
    }

    const requestBody = {
      originalUrl: originalUrl.trim(),
    };

    if (customAlias.trim()) {
      requestBody.customAlias = customAlias.trim();
    }

    if (expiresAt) {
      requestBody.expiresAt = expiresAt;
    }

    try {
      setLoading(true);

      const response = await fetch(`${API_BASE_URL}/api/urls`, {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
        },
        body: JSON.stringify(requestBody),
      });

      const data = await response.json();

      if (!response.ok) {
        if (data.messages) {
          const validationMessage = Object.values(data.messages)[0];
          throw new Error(validationMessage);
        }

        throw new Error(data.message || "Unable to create short URL.");
      }

      setShortUrl(data.shortUrl);
      setCreatedShortCode(data.shortCode);
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  const handleCopy = async () => {
    try {
      await navigator.clipboard.writeText(shortUrl);
      setCopyMessage("Copied!");
    } catch {
      setCopyMessage("Could not copy the link.");
    }
  };

  const handleReset = () => {
    setOriginalUrl("");
    setCustomAlias("");
    setExpiresAt("");
    setShortUrl("");
    setCreatedShortCode("");
    setError("");
    setCopyMessage("");
  };

  const handleAnalytics = async (event) => {
    event.preventDefault();

    setAnalytics(null);
    setAnalyticsError("");

    if (!analyticsCode.trim()) {
      setAnalyticsError("Please enter a short code.");
      return;
    }

    try {
      setAnalyticsLoading(true);

      const response = await fetch(
        `${API_BASE_URL}/api/urls/${encodeURIComponent(
          analyticsCode.trim()
        )}`
      );

      const data = await response.json();

      if (!response.ok) {
        throw new Error(data.message || "Unable to retrieve analytics.");
      }

      setAnalytics(data);
    } catch (err) {
      setAnalyticsError(err.message);
    } finally {
      setAnalyticsLoading(false);
    }
  };

  const formatDate = (date) => {
    if (!date) {
      return "No expiration";
    }

    return new Date(date).toLocaleString();
  };

  return (
    <main className="page">
      <section className="hero">
        <div className="brand">
          <div className="logo">G</div>
          <span>GoShort</span>
        </div>

        <div className="hero-content">
          <p className="eyebrow">Fast. Simple. Reliable.</p>

          <h1>
            Turn long links into
            <span> short, shareable URLs.</span>
          </h1>

          <p className="description">
            Create clean short links, add a custom alias, optionally set an
            expiration time, and track link activity.
          </p>
        </div>
      </section>

      <section className="shortener-section">
        <div className="shortener-card">
          <form onSubmit={handleSubmit}>
            <div className="field">
              <label htmlFor="originalUrl">Long URL</label>

              <input
                id="originalUrl"
                type="url"
                placeholder="https://example.com/your/very/long/url"
                value={originalUrl}
                onChange={(event) => setOriginalUrl(event.target.value)}
              />
            </div>

            <div className="optional-grid">
              <div className="field">
                <label htmlFor="customAlias">
                  Custom alias <span>Optional</span>
                </label>

                <input
                  id="customAlias"
                  type="text"
                  placeholder="my-link"
                  value={customAlias}
                  onChange={(event) => setCustomAlias(event.target.value)}
                />
              </div>

              <div className="field">
                <label htmlFor="expiresAt">
                  Expiration <span>Optional</span>
                </label>

                <input
                  id="expiresAt"
                  type="datetime-local"
                  value={expiresAt}
                  onChange={(event) => setExpiresAt(event.target.value)}
                />
              </div>
            </div>

            <button
              className="shorten-button"
              type="submit"
              disabled={loading}
            >
              {loading ? "Creating link..." : "Shorten URL"}
            </button>
          </form>

          {error && <div className="message error-message">{error}</div>}

          {shortUrl && (
            <div className="result">
              <div>
                <p className="result-label">Your short URL</p>

                <a href={shortUrl} target="_blank" rel="noreferrer">
                  {shortUrl}
                </a>

                <p className="short-code">
                  Short code: <strong>{createdShortCode}</strong>
                </p>
              </div>

              <div className="result-actions">
                <button type="button" onClick={handleCopy}>
                  Copy
                </button>

                <button
                  type="button"
                  className="secondary-button"
                  onClick={handleReset}
                >
                  Create another
                </button>
              </div>

              {copyMessage && (
                <p className="copy-message">{copyMessage}</p>
              )}
            </div>
          )}
        </div>

        <section className="analytics-section">
          <div className="section-heading">
            <p className="section-eyebrow">LINK INSIGHTS</p>
            <h2>Check URL Analytics</h2>

            <p>
              Enter your short code to view the link's click count and
              details.
            </p>
          </div>

          <div className="analytics-card">
            <form className="analytics-form" onSubmit={handleAnalytics}>
              <div className="field analytics-field">
                <label htmlFor="analyticsCode">Short code</label>

                <div className="analytics-search">
                  <input
                    id="analyticsCode"
                    type="text"
                    placeholder="Example: Ab3XyP"
                    value={analyticsCode}
                    onChange={(event) =>
                      setAnalyticsCode(event.target.value)
                    }
                  />

                  <button type="submit" disabled={analyticsLoading}>
                    {analyticsLoading ? "Checking..." : "View Analytics"}
                  </button>
                </div>
              </div>
            </form>

            {analyticsError && (
              <div className="message error-message">
                {analyticsError}
              </div>
            )}

            {analytics && (
              <div className="analytics-result">
                <div className="analytics-stat highlight-stat">
                  <span>Clicks</span>
                  <strong>{analytics.clickCount}</strong>
                </div>

                <div className="analytics-details">
                  <div>
                    <span>Short code</span>
                    <strong>{analytics.shortCode}</strong>
                  </div>

                  <div>
                    <span>Created</span>
                    <strong>{formatDate(analytics.createdAt)}</strong>
                  </div>

                  <div>
                    <span>Expires</span>
                    <strong>{formatDate(analytics.expiresAt)}</strong>
                  </div>

                  <div className="full-detail">
                    <span>Short URL</span>

                    <a
                      href={analytics.shortUrl}
                      target="_blank"
                      rel="noreferrer"
                    >
                      {analytics.shortUrl}
                    </a>
                  </div>

                  <div className="full-detail">
                    <span>Original URL</span>

                    <a
                      href={analytics.originalUrl}
                      target="_blank"
                      rel="noreferrer"
                    >
                      {analytics.originalUrl}
                    </a>
                  </div>
                </div>
              </div>
            )}
          </div>
        </section>

        <div className="features">
          <article>
            <h2>Custom links</h2>
            <p>Create memorable aliases instead of random short codes.</p>
          </article>

          <article>
            <h2>Expiration</h2>
            <p>Choose when a short URL should stop working.</p>
          </article>

          <article>
            <h2>Analytics</h2>
            <p>Track click counts and other link information.</p>
          </article>
        </div>
      </section>
    </main>
  );
}

export default App;