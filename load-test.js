import http from 'k6/http';
import { check, sleep } from 'k6';

export const options = {
  vus: 25,
  duration: '2m',
};

export default function () {
  const response = http.get(
    'https://dispute-engine.onrender.com/api/transactions'
  );

  check(response, {
    'status is 200': (r) => r.status === 200,
  });

  sleep(1);
}