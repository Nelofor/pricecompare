import React,{useState} from 'react';
import {Search, MapPin, ArrowUpRight, Clock3, ShieldCheck, Zap, ShoppingBag, TrendingDown, RefreshCw} from 'lucide-react';
import {searchProducts,extractProductLink} from './api';
const money=n=>new Intl.NumberFormat('en-IN',{style:'currency',currency:'INR',maximumFractionDigits:0}).format(n);
const brandClass=s=>s.toLowerCase().replace(/[^a-z]/g,'');
const platformDomains={Flipkart:'flipkart.com',Amazon:'amazon.in',Blinkit:'blinkit.com','Swiggy Instamart':'swiggy.com',Zepto:'zepto.com',BigBasket:'bigbasket.com',Myntra:'myntra.com'};
const platformIcon=platform=>`https://www.google.com/s2/favicons?domain=${platformDomains[platform]||''}&sz=128`;
export default function App(){
 const [query,setQuery]=useState(''); const [brand,setBrand]=useState(''); const [model,setModel]=useState(''); const [spec,setSpec]=useState(''); const [variant,setVariant]=useState(''); const [quantity,setQuantity]=useState(''); const [sku,setSku]=useState('');
 const [pin,setPin]=useState('520001'); const [items,setItems]=useState([]); const [loading,setLoading]=useState(false); const [error,setError]=useState(''); const [searched,setSearched]=useState(false);
  const [productLink,setProductLink]=useState(''); const [extracting,setExtracting]=useState(false); const [importedLink,setImportedLink]=useState(false); const [sourceUrl,setSourceUrl]=useState('');
 async function extractLink(e){e?.preventDefault();if(!productLink.trim()){setError('Paste a supported retailer product link.');return;}setExtracting(true);setError('');
   try{const details=await extractProductLink(productLink.trim()); setSourceUrl(productLink.trim()); if(details.title){setModel(details.title);setBrand(details.source?details.source.split('.')[0]:brand);setImportedLink(true);}setError(details.title?'':'No product title was found in this page; enter the available details manually.');return details;}
  catch(err){setError(err.message);}finally{setExtracting(false);}
   return null;
 }
  const hasOptionalDetails=()=>[brand,model,spec,variant,quantity,sku].some(v=>v.trim());
 async function run(e){e?.preventDefault();
   if(!productLink.trim()&&!hasOptionalDetails()){setError('Paste a product link or enter at least one product detail.');return;}
   let currentBrand=brand.trim(), currentModel=model.trim(), currentSpec=spec.trim(), currentVariant=variant.trim(), currentQuantity=quantity.trim(), currentSku=sku.trim();
   if(productLink.trim()&&!importedLink){
    const details=await extractLink();
    if(!details) return;
    if(details.title&&!currentModel){currentModel=details.title;setModel(details.title);}
    if(details.source&&!currentBrand){currentBrand=details.source.split('.')[0];setBrand(currentBrand);}
   }
   const exactQuery=[currentBrand,currentModel,currentSpec,currentVariant,currentQuantity,currentSku].filter(Boolean).join(' · ');
   if(!exactQuery){setError('The link did not provide searchable product details. Enter at least one detail manually.');return;}
  setQuery(exactQuery);setLoading(true);setError('');setSearched(true);
  try{setItems(await searchProducts(exactQuery,pin.trim()));}catch(err){setError(err.message+' — check that the backend is running.');setItems([]);}finally{setLoading(false);}}
 const product=items[0]; const prices=product?.prices||[]; const lowest=prices.filter(p=>p.available).sort((a,b)=>a.price-b.price)[0];
 const retailerUrl=(platform,url)=>{
  if(!sourceUrl) return url;
  try{const sourceHost=new URL(sourceUrl).hostname.replace(/^www\./,''); const domain=(platformDomains[platform]||'').replace(/^www\./,''); if(sourceHost===domain||sourceHost.endsWith('.'+domain)) return sourceUrl;}catch{}
  return url;
 };
 return <div className="page"><header className="top"><a className="logo" href="#"><span className="logo-icon"><ShoppingBag size={20}/></span>price<span>compare</span></a><div className="top-note"><ShieldCheck size={15}/> Compare with price transparency</div></header>
 <main><section className="hero"><div className="eyebrow"><Zap size={14}/> SMARTER SHOPPING STARTS HERE</div><h1>Find the best price.<br/><em>Skip the tab-hopping.</em></h1><p className="intro">Search once and compare product offers across shopping platforms in one place.</p>
 <form className="exact-search" onSubmit={run}>
  <div className="exact-heading"><Search size={18}/><div><strong>Mention the exact company product</strong><small>Paste a link or enter any available details; fields are optional.</small></div></div>
  <div className="link-import"><label htmlFor="product-link">Or paste a product link</label><div><input id="product-link" value={productLink} onChange={e=>{setProductLink(e.target.value);setImportedLink(false);setSourceUrl('');}} placeholder="https://www.amazon.in/... or other supported retailer link"/><button type="button" onClick={extractLink} disabled={extracting}>{extracting?'Reading…':'Import details'}</button></div></div>
  <div className="exact-grid">
   <label><span>Company / brand</span><input value={brand} onChange={e=>setBrand(e.target.value)} placeholder="e.g. Apple"/></label>
   <label><span>Exact model</span><input value={model} onChange={e=>setModel(e.target.value)} placeholder="e.g. iPhone 16"/></label>
   <label><span>Storage / size</span><input value={spec} onChange={e=>setSpec(e.target.value)} placeholder="e.g. 128 GB"/></label>
   <label><span>Color / variant</span><input value={variant} onChange={e=>setVariant(e.target.value)} placeholder="e.g. Black"/></label>
   <label><span>Quantity / pack</span><input value={quantity} onChange={e=>setQuantity(e.target.value)} placeholder="e.g. 1 unit"/></label>
   <label><span>SKU / MPN</span><input value={sku} onChange={e=>setSku(e.target.value)} placeholder="Exact SKU or MPN"/></label>
  </div>
  <div className="exact-actions"><div className="pin-input"><MapPin size={17}/><input value={pin} onChange={e=>setPin(e.target.value)} maxLength={6} placeholder="PIN code" aria-label="Delivery PIN code"/></div><button disabled={loading}>{loading?'Searching…':'Compare exact product'} <ArrowUpRight size={17}/></button></div>
 </form>
 </section>
 {error&&<div className="error">{error}</div>}
 {product&&<section className="results"><div className="results-head"><div><div className="eyebrow">PRICE COMPARISON</div><h2>{product.name}</h2><p>Delivery PIN code: {pin||'Not specified'}</p></div><button className="refresh" onClick={run}><RefreshCw size={15}/> Refresh</button></div>
 {product.imageUrl&&<div className="product-hero"><img src={product.imageUrl} alt={product.name}/><div><strong>{product.name}</strong><small>Illustrative product image — exact retailer listing and live availability are not guaranteed.</small></div></div>}
 {lowest&&<div className="best"><div className="best-icon"><TrendingDown size={22}/></div><div><small>LOWEST DEMO / LIVE OFFER</small><strong>{money(lowest.price)}</strong><span>at {lowest.platform}</span></div><div className="best-right">{lowest.dataMode==='DEMO'?'Illustrative sample price':'Provider-reported price'}</div></div>}
 <div className="price-list">{prices.map((p,i)=>{const url=retailerUrl(p.platform,p.productUrl);return <article className="price-card" key={p.platform}><div className="store"><div className={'store-mark '+brandClass(p.platform)}><img src={platformIcon(p.platform)} alt={`${p.platform} app icon`}/></div><div><strong>{p.platform}</strong><small>{p.dataMode==='DEMO'?'Sample data · exact-match search':'Provider data'} · {p.available?'In stock':'Unavailable'}</small></div></div><div className="offer-price"><strong>{money(p.price)}</strong><small><Clock3 size={12}/> {p.fetchedAt?new Date(p.fetchedAt).toLocaleString():'Timestamp unavailable'}</small></div>{i===0&&p.available&&<span className="lowest-tag">LOWEST</span>}{url?<a className="visit" href={url} target="_blank" rel="noreferrer">Open exact match <ArrowUpRight size={14}/></a>:<span className="no-link">Link unavailable</span>}</article>;})}</div>
 <p className="disclaimer">Prices and availability can vary by seller, offer and location. Confirm the final amount on the retailer's website. Demo prices are not real-time retail quotes.</p></section>}
 {searched&&!loading&&!product&&!error&&<div className="empty">No matching products found. Try another search.</div>}
 {!searched&&<section className="how"><div className="eyebrow">HOW IT WORKS</div><div className="how-grid"><div><span>01</span><h3>Search once</h3><p>Enter the product and delivery PIN code.</p></div><div><span>02</span><h3>Compare offers</h3><p>Review prices, availability and source timestamps.</p></div><div><span>03</span><h3>Choose confidently</h3><p>Visit the retailer to verify and complete your purchase.</p></div></div></section>}
 <section className="notice"><ShieldCheck size={18}/><p><b>Transparency first.</b> This starter currently uses clearly labelled demo prices. Real retailer prices appear only after approved API or data-provider integrations are configured.</p></section></main>
 <footer><span>© {new Date().getFullYear()} PriceCompare</span><span>Compare smart. Shop informed.</span></footer></div>
}
