import { useCallback, useEffect, useState } from 'react';
import { apiFetch } from '../api/client';
import type { Loan } from '../api/types';

export function MyLoansPage() {
  const [loans, setLoans] = useState<Loan[]>([]);
  const [error, setError] = useState<string | null>(null);

  const load = useCallback(() => {
    apiFetch<Loan[]>('/loans/my').then(setLoans).catch((e: unknown) => setError(String(e)));
  }, []);

  useEffect(load, [load]);

  async function giveBack(id: number) {
    try {
      await apiFetch<Loan>(`/loans/${id}/return`, { method: 'POST' });
      load();
    } catch (e) {
      setError(e instanceof Error ? e.message : String(e));
    }
  }

  return (
    <section>
      <h2>Мои выдачи</h2>
      {error && <p className="error">{error}</p>}
      {loans.length === 0 ? <p className="muted">Выдач пока нет.</p> : (
        <table>
          <thead><tr><th>Книга</th><th>Взята</th><th>Вернуть до</th><th>Статус</th><th /></tr></thead>
          <tbody>
            {loans.map((loan) => (
              <tr key={loan.id}>
                <td>{loan.bookTitle}</td>
                <td>{loan.borrowedOn}</td>
                <td>{loan.dueOn}</td>
                <td className={loan.overdue ? 'error' : undefined}>
                  {loan.returnedOn ? `возвращена ${loan.returnedOn}` : loan.overdue ? 'просрочена' : 'на руках'}
                </td>
                <td>{!loan.returnedOn && <button onClick={() => giveBack(loan.id)}>Вернуть</button>}</td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </section>
  );
}
