import sys
import xml.etree.ElementTree as ET

xml_file = sys.argv[1] if len(sys.argv) > 1 else 'module_dump.xml'
tree = ET.parse(xml_file)
for n in tree.iter('node'):
    text = n.attrib.get('text', '').strip()
    res_id = n.attrib.get('resource-id', '').split('/')[-1]
    bounds = n.attrib.get('bounds', '')
    desc = n.attrib.get('content-desc', '').strip()
    if text or desc:
        print(f"[{bounds}] id={res_id} text='{text}' desc='{desc}'")
