
import React, { useEffect, useState } from 'react';
import { createRoot } from 'react-dom/client';
import {
  Activity, ShieldAlert, Server, Zap, RefreshCw,
  Play, Terminal, Clock3, CheckCircle2
} from 'lucide-react';
import './style.css';

function App() {
  const [data, setData] = useState(null);
  const [history, setHistory] = useState([]);
  const [busy, setBusy] = useState(false);
  const [endpoint, setEndpoint] = useState('/api/users');
  const [response, setResponse] = useState(null);
  const [testing, setTesting] = useState(false);
  const [lastUpdated, setLastUpdated] = useState('');

  async function refresh() {
    try {
      const r = await fetch('/api/metrics/snapshot');

      if (!r.ok) throw new Error('Metrics request failed');

      const d = await r.json();

      setData(d);
      setLastUpdated(new Date().toLocaleTimeString());

      setHistory(h => [
        ...h.slice(-19),
        {
          time: new Date().toLocaleTimeString(),
          requests: Number(d.totalRequests) || 0,
          blocked: Number(d.blockedRequests) || 0
        }
      ]);
    } catch (e) {
      console.error('Metrics error:', e);
    }
  }

  useEffect(() => {
    refresh();
    const timer = setInterval(refresh, 2000);
    return () => clearInterval(timer);
  }, []);

  async function testAPI() {
    setTesting(true);
    setResponse(null);

    const start = Date.now();

    try {
      const r = await fetch(endpoint);
      const text = await r.text();

      let result;
      try {
        result = JSON.parse(text);
      } catch {
        result = text;
      }

      setResponse({
        status: r.status,
        ok: r.ok,
        time: Date.now() - start,
        body: result
      });
    } catch (e) {
      setResponse({
        status: 'ERROR',
        ok: false,
        time: Date.now() - start,
        body: e.message
      });
    }

    setTesting(false);
  }

  async function burst() {
    setBusy(true);

    await Promise.all(
      Array.from({ length: 60 }, (_, i) =>
        fetch('/api/products?demo=' + i, {
          headers: { 'X-User-Id': 'dashboard-demo' }
        }).catch(() => null)
      )
    );

    await refresh();
    setBusy(false);
  }

  const cards = [
    {
      label: 'Total Requests',
      value: data?.totalRequests ?? '—',
      icon: Activity
    },
    {
      label: 'Blocked Requests',
      value: data?.blockedRequests ?? '—',
      icon: ShieldAlert
    },
    {
      label: 'Failed Requests',
      value: data?.failedRequests ?? '—',
      icon: Zap
    },
    {
      label: 'Load Balancing',
      value: data?.strategy ?? '—',
      icon: Server
    }
  ];

  const maxRequests = Math.max(
    1,
    ...history.map(item => item.requests)
  );

  return (
    <main>
      <header>
        <div>
          <p className="eyebrow">SYSTEM OBSERVABILITY</p>
          <h1>API Gateway <span>Control Center</span></h1>
          <p className="sub">
            Monitor, test and analyze your microservices.
          </p>
        </div>

        <button onClick={refresh}>
          <RefreshCw size={16} /> Refresh
        </button>
      </header>

      <div className="statusbar">
        <span className="live">● GATEWAY MONITORING</span>
        <span>
          <Clock3 size={14} /> Last updated: {lastUpdated || 'Waiting...'}
        </span>
      </div>

      <section className="cards">
        {cards.map(({ label, value, icon: Icon }) => (
          <article className="card" key={label}>
            <div className="cardtop">
              <span>{label}</span>
              <Icon size={20} />
            </div>
            <strong>{value}</strong>
          </article>
        ))}
      </section>

      <section className="panel">
        <div className="panelhead">
          <div>
            <h2><Activity size={19} /> Traffic Analytics</h2>
            <p>Recent gateway request activity</p>
          </div>
          <span className="live">● LIVE</span>
        </div>

        <div className="chart">
          {history.map((item, index) => (
            <div className="bar-group" key={index}>
              <div
                className="bar"
                style={{
                  height: `${Math.max(
                    4,
                    (item.requests / maxRequests) * 150
                  )}px`
                }}
                title={`Requests: ${item.requests}`}
              />
              <div
                className="blocked-bar"
                style={{
                  height: `${Math.max(
                    2,
                    (item.blocked / maxRequests) * 150
                  )}px`
                }}
                title={`Blocked: ${item.blocked}`}
              />
            </div>
          ))}
        </div>

        <div className="chart-legend">
          <span><i className="legend-request" /> Total requests</span>
          <span><i className="legend-blocked" /> Blocked requests</span>
        </div>
      </section>

      <section className="panel">
        <div className="panelhead">
          <div>
            <h2><Server size={19} /> Backend Services</h2>
            <p>Backend information reported by the gateway</p>
          </div>
          <span className="live">● MONITORING</span>
        </div>

        <div className="services">
          {data?.backends
            ? Object.entries(data.backends).map(([name, items]) => (
                <div className="service" key={name}>
                  <h3>{name} service</h3>

                  {items.map((b, i) => (
                    <div className="backend" key={b.url || i}>
                      <span>{b.url}</span>
                      <span className={
                        b.circuit === 'CLOSED' ? 'ok' : 'warn'
                      }>
                        {b.circuit}
                      </span>
                      <small>{b.active} active</small>
                    </div>
                  ))}
                </div>
              ))
            : <p>Waiting for gateway metrics...</p>}
        </div>
      </section>

      <section className="panel">
        <div className="panelhead">
          <div>
            <h2><Terminal size={19} /> API Testing Console</h2>
            <p>Send a GET request through your API Gateway.</p>
          </div>
        </div>

        <div className="api-controls">
          <select
            value={endpoint}
            onChange={e => setEndpoint(e.target.value)}
          >
            <option value="/api/users">Users API</option>
            <option value="/api/products">Products API</option>
            <option value="/api/orders">Orders API</option>
          </select>

          <button
            className="primary"
            onClick={testAPI}
            disabled={testing}
          >
            <Play size={15} />
            {testing ? 'Testing...' : 'Send Request'}
          </button>
        </div>

        {response && (
          <div className="response">
            <div className="response-head">
              <strong>API Response</strong>
              <span className={response.ok ? 'ok' : 'warn'}>
                {response.status}
              </span>
              <small>{response.time} ms</small>
            </div>

            <pre>{JSON.stringify(response.body, null, 2)}</pre>
          </div>
        )}
      </section>

      <section className="panel">
        <div className="panelhead">
          <div>
            <h2><Zap size={19} /> Traffic Simulation</h2>
            <p>Test the configured rate limiter.</p>
          </div>

          <button
            className="primary"
            onClick={burst}
            disabled={busy}
          >
            {busy ? 'Sending Requests...' : 'Simulate 60 Requests'}
          </button>
        </div>

        <p className="hint">
          Sends 60 demo requests to the Products API using one demo
          user ID. The rate limiter may reject some requests with HTTP 429.
        </p>
      </section>

      <section className="panel">
        <div className="panelhead">
          <div>
            <h2><CheckCircle2 size={19} /> Gateway Information</h2>
            <p>Project configuration</p>
          </div>
        </div>

        <div className="info-grid">
          <div><span>Rate limit per user</span><strong>20 / 60 sec</strong></div>
          <div><span>Rate limit per IP</span><strong>40 / 60 sec</strong></div>
          <div><span>Circuit breaker threshold</span><strong>3 failures</strong></div>
          <div><span>Monitoring interval</span><strong>2 seconds</strong></div>
        </div>
      </section>

      <footer>
        Real-Time API Gateway · Live Metrics · Microservices Monitoring
      </footer>
    </main>
  );
}

createRoot(document.getElementById('root')).render(<App />);
