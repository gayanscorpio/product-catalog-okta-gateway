import { useOrders } from "../api/hooks";

export default function Orders() {
    const { data, isLoading, error } = useOrders();

    if (isLoading) return <p>Loading orders…</p>;
    if (error || !data) return <p>Could not load orders.</p>;
    if (data.length === 0) return <p>No orders yet.</p>;

    return (
        <section>
            <h2>My orders</h2>
            <ul>
                {data.map((o) => (
                    <li key={o.id}>
                        #{o.id} · {o.status} · {o.total.toFixed(2)} · {new Date(o.createdAt).toLocaleString()}
                        <ul>
                            {o.lines.map((l) => (
                                <li key={l.productId}>{l.qty} × {l.name} @ {l.unitPrice.toFixed(2)}</li>
                            ))}
                        </ul>
                    </li>
                ))}
            </ul>
        </section>
    );
}
