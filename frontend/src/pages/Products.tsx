import { useRef, useState } from "react";
import { useCreateOrder, useProducts } from "../api/hooks";

export default function Products() {
    const { data, isLoading, error } = useProducts();
    const createOrder = useCreateOrder();
    const [cart, setCart] = useState<Record<number, number>>({});
    // one key per checkout attempt; renewed only after the order was accepted
    const key = useRef(crypto.randomUUID());

    if (isLoading) return <p>Loading products…</p>;
    if (error || !data) return <p>Could not load products.</p>;

    const items = Object.entries(cart)
        .filter(([, qty]) => qty > 0)
        .map(([productId, qty]) => ({ productId: Number(productId), qty }));

    const placeOrder = () =>
        createOrder.mutate(
            { request: { items }, key: key.current },
            {
                onSuccess: () => {
                    setCart({});
                    key.current = crypto.randomUUID();
                },
            }
        );

    return (
        <section>
            <h2>Products</h2>
            <table>
                <thead>
                    <tr><th>Name</th><th>Description</th><th>Price</th><th>Qty</th></tr>
                </thead>
                <tbody>
                    {data.items.map((p) => (
                        <tr key={p.id}>
                            <td>{p.name}</td>
                            <td>{p.description}</td>
                            <td>{p.price.toFixed(2)}</td>
                            <td>
                                <input
                                    type="number" min={0} max={100} style={{ width: 60 }}
                                    value={cart[p.id] ?? 0}
                                    onChange={(e) => setCart({ ...cart, [p.id]: Number(e.target.value) })}
                                />
                            </td>
                        </tr>
                    ))}
                </tbody>
            </table>
            <button disabled={items.length === 0 || createOrder.isPending} onClick={placeOrder}>
                {createOrder.isPending ? "Placing order…" : "Place order"}
            </button>
            {createOrder.isError && <p role="alert">Could not place the order. Please try again.</p>}
            {createOrder.data && <p>Order #{createOrder.data.id}: {createOrder.data.status}</p>}
        </section>
    );
}
