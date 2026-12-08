import http from 'k6/http';
import { check, sleep } from 'k6';
export const options = { stages: [ { duration: '20s', target: 10 }, { duration: '40s', target: 30 }, { duration: '20s', target: 0 } ], thresholds: { http_req_duration: ['p(95)<500'], http_req_failed: ['rate<0.10'] } };
export default function () {
  const user = `load-user-${__VU}`;
  const response = http.get('http://localhost:8080/api/products', { headers: { 'X-User-Id': user } });
  check(response, { 'gateway responded': r => [200, 429, 502, 503].includes(r.status) });
  sleep(0.2);
}
