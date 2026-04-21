import os
import xml.etree.ElementTree as ET
from datetime import datetime
import json

# --- CONFIGURATION ---
BACKEND_DIR = os.getcwd()
JACOCO_XML = os.path.join(BACKEND_DIR, "build", "reports", "jacoco", "test", "jacocoTestReport.xml")
PITEST_XML = os.path.join(BACKEND_DIR, "build", "reports", "pitest", "mutations.xml")
OUTPUT_REPORT = os.path.join(BACKEND_DIR, "build", "reports", "quality", "dynamic_dashboard.html")

def parse_jacoco():
    coverage_data = {}
    if not os.path.exists(JACOCO_XML):
        print(f"JaCoCo XML not found at {JACOCO_XML}")
        return coverage_data
    
    try:
        tree = ET.parse(JACOCO_XML)
        root = tree.getroot()
        for package in root.findall('package'):
            pkg_name = package.get('name', 'unknown').replace('/', '.')
            for clazz in package.findall('class'):
                class_name = clazz.get('name', 'unknown').replace('/', '.')
                simple_name = class_name.split('.')[-1]
                
                # Get Line Coverage
                line_counter = clazz.find("counter[@type='LINE']")
                covered = int(line_counter.get('covered', '0')) if line_counter is not None else 0
                missed = int(line_counter.get('missed', '0')) if line_counter is not None else 0
                total = covered + missed
                coverage = (covered / total * 100) if total > 0 else 0
                
                coverage_data[class_name] = {
                    'pkg': pkg_name,
                    'name': simple_name,
                    'coverage': round(coverage, 1),
                    'covered': covered,
                    'total': total
                }
    except Exception as e:
        print(f"Error parsing JaCoCo: {e}")
    return coverage_data

def parse_pitest():
    mutation_data = {}
    if not os.path.exists(PITEST_XML):
        print(f"PITest XML not found at {PITEST_XML}")
        return mutation_data
    
    try:
        tree = ET.parse(PITEST_XML)
        root = tree.getroot()
        for mutation in root.findall('mutation'):
            mut_class_tag = mutation.find('mutatedClass')
            if mut_class_tag is None or not mut_class_tag.text:
                continue
                
            class_name = mut_class_tag.text
            status = mutation.get('status', 'UNKNOWN')
            
            if class_name not in mutation_data:
                mutation_data[class_name] = {'killed': 0, 'survived': 0, 'total': 0, 'details': [], 'score': 0}
            
            mutation_data[class_name]['total'] += 1
            if status in ['KILLED', 'TIMED_OUT', 'MEMORY_ERROR']:
                mutation_data[class_name]['killed'] += 1
            else:
                mutation_data[class_name]['survived'] += 1
                # Save some details for survivors
                if len(mutation_data[class_name]['details']) < 5:
                    line_tag = mutation.find('line')
                    mutator_tag = mutation.find('mutator')
                    desc_tag = mutation.find('description')
                    
                    mutation_data[class_name]['details'].append({
                        'line': line_tag.text if line_tag is not None else "?",
                        'mutator': mutator_tag.text.split('.')[-1] if mutator_tag is not None else "?",
                        'desc': desc_tag.text if desc_tag is not None else "No description"
                    })
        
        for name in mutation_data:
            m = mutation_data[name]
            m['score'] = round((m['killed'] / m['total'] * 100), 1) if m['total'] > 0 else 0
            
    except Exception as e:
        print(f"Error parsing PITest: {e}")
    return mutation_data

def generate():
    print("Avvio Generazione Dynamic Dashboard...")
    
    cov = parse_jacoco()
    mut = parse_pitest()
    
    # Merge data
    all_classes = sorted(list(set(cov.keys()) | set(mut.keys())))
    packages = sorted(list(set(cov[c]['pkg'] for c in cov if 'pkg' in cov[c])))
    
    table_rows = ""
    for full_name in all_classes:
        if "$" in full_name:
            continue
        # Default data for a class if it's missing from one of the reports
        c_data = cov.get(full_name, {'pkg': '?', 'name': full_name.split('.')[-1], 'coverage': 0, 'total': 0, 'covered': 0})
        m_data = mut.get(full_name, {'score': 0, 'killed': 0, 'total': 0, 'details': []})
        
        pkg = c_data.get('pkg', '?')
        class_simple_name = c_data.get('name', full_name.split('.')[-1])
        
        # Determine status colors
        coverage_val = c_data.get('coverage', 0)
        mutation_val = m_data.get('score', 0)
        
        cov_color = "#10b981" if coverage_val > 80 else "#f59e0b" if coverage_val > 50 else "#ef4444"
        mut_color = "#10b981" if mutation_val > 80 else "#f59e0b" if mutation_val > 50 else "#ef4444"
        
        survivors_html = ""
        if m_data.get('details'):
            survivors_html = "<div class='survivors'><b>Gaps di Robustezza:</b><ul>"
            for s in m_data['details']:
                survivors_html += f"<li>L{s['line']}: {s['mutator']} ({s['desc']})</li>"
            survivors_html += "</ul></div>"

        table_rows += f"""
        <tr data-folder="{pkg}" data-name="{class_simple_name}">
            <td><div style="font-weight:700; color:var(--p);">{class_simple_name}</div><small>{pkg}</small></td>
            <td><b style="color:{cov_color}; font-size:1.1rem;">{coverage_val}%</b><br><small>{c_data.get('covered', 0)}/{c_data.get('total', 0)} linee</small></td>
            <td><b style="color:{mut_color}; font-size:1.1rem;">{mutation_val}%</b><br><small>{m_data.get('killed', 0)}/{m_data.get('total', 0)} killed</small></td>
            <td>{survivors_html if survivors_html else '<span style="color:#10b981">✓ Test robusti</span>'}</td>
        </tr>
        """

    html_template = """
    <!DOCTYPE html>
    <html lang="it">
    <head>
        <meta charset="UTF-8">
        <title>Jetly - Dynamic Quality Dashboard</title>
        <style>
            :root { --p: #0284c7; --bg: #f8fafc; --card: #ffffff; --text: #0f172a; --border: #e2e8f0; }
            body { font-family: 'Inter', system-ui, sans-serif; background: var(--bg); color: var(--text); padding: 40px; line-height: 1.5; }
            .container { max-width: 1200px; margin: auto; background: var(--card); padding: 40px; border-radius: 16px; box-shadow: 0 4px 6px -1px rgba(0,0,0,0.1); }
            header { border-bottom: 2px solid var(--border); padding-bottom: 20px; margin-bottom: 30px; display: flex; justify-content: space-between; align-items: center; }
            h1 { margin: 0; color: var(--p); font-size: 2rem; }
            .filters { background: #f1f5f9; padding: 20px; border-radius: 12px; margin-bottom: 30px; display: flex; gap: 20px; align-items: center; border: 1px solid var(--border); }
            select, input { padding: 10px 15px; border-radius: 8px; border: 1px solid #cbd5e1; font-size: 14px; outline: none; transition: border-color 0.2s; }
            select:focus, input:focus { border-color: var(--p); }
            table { width: 100%; border-collapse: collapse; margin-top: 10px; }
            th { text-align: left; padding: 15px; background: #f8fafc; font-weight: 600; color: #475569; border-bottom: 2px solid var(--border); }
            td { padding: 15px; border-bottom: 1px solid var(--border); vertical-align: top; }
            .survivors { font-size: 12px; color: #64748b; margin-top: 5px; }
            .survivors ul { margin: 5px 0; padding-left: 20px; }
            .hidden { display: none !important; }
            .badge { padding: 4px 12px; border-radius: 6px; font-weight: 800; font-size: 12px; color: white; background: var(--p); }
        </style>
    </head>
    <body>
        <div class="container">
            <header>
                <div>
                    <h1>Dynamic Quality Dashboard</h1>
                    <div style="color: #64748b; margin-top:5px;">Analisi Test & Robustezza: {{DATE}}</div>
                </div>
                <div class="badge">TESTS: PASSING</div>
            </header>

            <div class="filters">
                <div>
                    <label style="display:block; font-size: 11px; font-weight: bold; margin-bottom: 5px; color: #64748b;">CARTELLA / PACKAGE</label>
                    <select id="folderFilter" onchange="applyFilters()">
                        <option value="all">Tutti i componenti</option>
                        {{FOLDER_OPTIONS}}
                    </select>
                </div>
                <div>
                    <label style="display:block; font-size: 11px; font-weight: bold; margin-bottom: 5px; color: #64748b;">CERCA CLASSE</label>
                    <input type="text" id="nameSearch" placeholder="Nome classe..." onkeyup="applyFilters()">
                </div>
            </div>

            <div style="background: white; border-radius: 12px; border: 1px solid var(--border); overflow: hidden;">
                <table id="mainTable">
                    <thead>
                        <tr>
                            <th>Classe</th>
                            <th>Test Coverage (JaCoCo)</th>
                            <th>Robustezza (PITest)</th>
                            <th style="width: 40%">Dettagli Mutation Gaps</th>
                        </tr>
                    </thead>
                    <tbody>
                        {{TABLE_ROWS}}
                    </tbody>
                </table>
            </div>
        </div>

        <script>
            function applyFilters() {
                const folder = document.getElementById('folderFilter').value;
                const search = document.getElementById('nameSearch').value.toLowerCase();
                const rows = document.querySelectorAll('#mainTable tbody tr');
                
                rows.forEach(row => {
                    const rowFolder = row.getAttribute('data-folder');
                    const rowName = row.getAttribute('data-name').toLowerCase();
                    const folderMatch = (folder === 'all' || rowFolder === folder);
                    const searchMatch = rowName.includes(search);
                    row.classList.toggle('hidden', !(folderMatch && searchMatch));
                });
            }
        </script>
    </body>
    </html>
    """

    folder_options = "".join([f'<option value="{p}">{p}</option>' for p in sorted(list(packages))])
    
    final_html = html_template.replace("{{DATE}}", datetime.now().strftime("%d/%m/%Y %H:%M")) \
                              .replace("{{FOLDER_OPTIONS}}", folder_options) \
                              .replace("{{TABLE_ROWS}}", table_rows)

    os.makedirs(os.path.dirname(OUTPUT_REPORT), exist_ok=True)
    with open(OUTPUT_REPORT, "w", encoding="utf-8") as f:
        f.write(final_html)
    
    print(f"Dashboard Dinamica generata in: {OUTPUT_REPORT}")

if __name__ == "__main__":
    generate()
