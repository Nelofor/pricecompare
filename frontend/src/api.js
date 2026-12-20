const BASE=(import.meta.env.VITE_API_BASE_URL||'http://localhost:8080').replace(/\/$/,'');
export async function searchProducts(q,pinCode){const u=new URL(BASE+'/api/v1/products/search');u.searchParams.set('q',q);u.searchParams.set('pinCode',pinCode);const r=await fetch(u);if(!r.ok)throw new Error('Search failed ('+r.status+')');return r.json();}

export async function extractProductLink(url){
 const r=await fetch(BASE+'/api/v1/products/extract-link',{method:'POST',headers:{'Content-Type':'application/json'},body:JSON.stringify({url})});
 const body=await r.json().catch(()=>({}));
 if(!r.ok) throw new Error(body.error||'Could not read product link');
 return body;
}
