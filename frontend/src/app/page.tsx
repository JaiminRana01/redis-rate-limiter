type RequestLog = {
  id: number;
  clientName: string;
  endpoint: string;
  requestedAt: string;
  allowed: boolean;
};

async function getLogs(): Promise<RequestLog[]> {
  const res = await fetch("http://localhost:8080/api/logs");

  if (!res.ok) {
    throw new Error("Failed to fetch logs");
  }

  return res.json();
}

export default async function Home() {
  const logs = await getLogs();

  return (
    <main className="p-8">
      <h1 className="text-2xl font-bold mb-4">Rate Limiter — Recent Requests</h1>
      <table className="w-full text-left border-collapse">
        <thead>
          <tr className="border-b">
            <th className="p-2">Client</th>
            <th className="p-2">Endpoint</th>
            <th className="p-2">Time</th>
            <th className="p-2">Status</th>
          </tr>
        </thead>
        <tbody>
          {logs.map((log) => (
            <tr key={log.id} className="border-b">
              <td className="p-2">{log.clientName}</td>
              <td className="p-2">{log.endpoint}</td>
              <td className="p-2">{new Date(log.requestedAt).toLocaleString()}</td>
              <td className={`p-2 font-medium ${log.allowed ? "text-green-600" : "text-red-600"}`}>
                {log.allowed ? "Allowed" : "Blocked"}
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </main>
  );
}
